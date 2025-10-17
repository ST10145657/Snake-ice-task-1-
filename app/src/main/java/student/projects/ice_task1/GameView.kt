package student.projects.ice_task1

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class GameView
    (context: Context, attrs: AttributeSet?) : SurfaceView(context, attrs), Runnable
    {

        private val thread = Thread(this)
        private var isPlaying = true
        private val paint = Paint()
        private var snake = mutableListOf(Point(5, 5))
        private var direction = Direction.RIGHT
        private var food = Point(10, 10)
        private var cellSize = 60
        private var score = 0
        private val db = FirebaseFirestore.getInstance()
        private val auth = FirebaseAuth.getInstance()

        private enum class Direction { UP, DOWN, LEFT, RIGHT }

        init {
            setOnTouchListener(SwipeListener(context))
        }

        override fun run() {
            while (isPlaying) {
                update()
                draw()
                Thread.sleep(200)
            }
        }

        private fun update() {
            val head = Point(snake.first())

            when (direction) {
                Direction.UP -> head.y--
                Direction.DOWN -> head.y++
                Direction.LEFT -> head.x--
                Direction.RIGHT -> head.x++
            }

            snake.add(0, head)

            if (head == food) {
                score++
                spawnFood()
            } else {
                snake.removeLast()
            }

            if (checkCollision()) {
                gameOver()
            }
        }

        private fun draw() {
            if (!holder.surface.isValid) return
            val canvas = holder.lockCanvas()
            canvas.drawColor(Color.BLACK)
            paint.color = Color.GREEN

            for (p in snake) {
                canvas.drawRect(
                    (p.x * cellSize).toFloat(),
                    (p.y * cellSize).toFloat(),
                    ((p.x + 1) * cellSize).toFloat(),
                    ((p.y + 1) * cellSize).toFloat(),
                    paint
                )
            }

            paint.color = Color.RED
            canvas.drawRect(
                (food.x * cellSize).toFloat(),
                (food.y * cellSize).toFloat(),
                ((food.x + 1) * cellSize).toFloat(),
                ((food.y + 1) * cellSize).toFloat(),
                paint
            )

            paint.color = Color.WHITE
            paint.textSize = 50f
            canvas.drawText("Score: $score", 50f, 100f, paint)

            holder.unlockCanvasAndPost(canvas)
        }

        private fun spawnFood() {
            food = Point(Random.nextInt(0, width / cellSize), Random.nextInt(0, height / cellSize))
        }

        private fun checkCollision(): Boolean {
            val head = snake.first()
            if (head.x < 0 || head.y < 0 || head.x >= width / cellSize || head.y >= height / cellSize)
                return true
            if (snake.drop(1).contains(head))
                return true
            return false
        }

        private fun gameOver() {
            isPlaying = false
            saveScoreToFirestore()
            (context as? MainActivity)?.showGameOver(score)
        }

        private fun saveScoreToFirestore() {
            val user = auth.currentUser ?: return
            val scoreData = hashMapOf(
                "username" to user.email,
                "score" to score,
                "timestamp" to System.currentTimeMillis()
            )
            db.collection("scores").add(scoreData)
        }

        fun changeDirection(newDir: Direction) {
            if ((direction == Direction.UP && newDir != Direction.DOWN) ||
                (direction == Direction.DOWN && newDir != Direction.UP) ||
                (direction == Direction.LEFT && newDir != Direction.RIGHT) ||
                (direction == Direction.RIGHT && newDir != Direction.LEFT)
            ) direction = newDir
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            isPlaying = true
            thread.start()
        }

        override fun onDetachedFromWindow() {
            super.onDetachedFromWindow()
            isPlaying = false
        }

        inner class SwipeListener(context: Context) : OnTouchListener {
            private val gestureDetector =
                GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
                    private val SWIPE_THRESHOLD = 100
                    override fun onFling(
                        e1: MotionEvent,
                        e2: MotionEvent,
                        velocityX: Float,
                        velocityY: Float
                    ): Boolean {
                        val diffX = e2.x - e1.x
                        val diffY = e2.y - e1.y
                        if (Math.abs(diffX) > Math.abs(diffY)) {
                            if (diffX > SWIPE_THRESHOLD) changeDirection(Direction.RIGHT)
                            else if (diffX < -SWIPE_THRESHOLD) changeDirection(Direction.LEFT)
                        } else {
                            if (diffY > SWIPE_THRESHOLD) changeDirection(Direction.DOWN)
                            else if (diffY < -SWIPE_THRESHOLD) changeDirection(Direction.UP)
                        }
                        return true
                    }
                })

            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                gestureDetector.onTouchEvent(event!!)
                return true
            }
        }
    }
