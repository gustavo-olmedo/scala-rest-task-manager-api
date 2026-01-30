package domain

import java.time.Instant

sealed trait TaskStatus { def value: String }
object TaskStatus {
  case object Todo extends TaskStatus { val value = "todo" }
  case object InProgress extends TaskStatus { val value = "in-progress" }
  case object Done extends TaskStatus { val value = "done" }

  val all: Set[TaskStatus] = Set(Todo, InProgress, Done)

  def fromString(s: String): Option[TaskStatus] =
    all.find(_.value == s.toLowerCase)
}

final case class Task(
    id: Long,
    title: String,
    description: Option[String],
    status: TaskStatus,
    createdAt: Instant,
    updatedAt: Instant
)
