package api.dto

import domain.{Task, TaskStatus}
import play.api.libs.json._
import play.api.libs.functional.syntax._
import java.time.Instant

final case class CreateTaskRequest(
    title: String,
    description: Option[String]
)

final case class UpdateTaskRequest(
    title: Option[String],
    description: Option[Option[String]],
    status: Option[String]
)

final case class TaskResponse(
    id: Long,
    title: String,
    description: Option[String],
    status: String,
    createdAt: Instant,
    updatedAt: Instant
)

object TaskJson {
  // Instant format (ISO-8601)
  implicit val instantFormat: Format[Instant] =
    Format(
      Reads.instantReads,
      Writes.temporalWrites[Instant, java.time.format.DateTimeFormatter](
        java.time.format.DateTimeFormatter.ISO_INSTANT
      )
    )

  implicit val createReads: Reads[CreateTaskRequest] = (
    (__ \ "title").read[String] and
      (__ \ "description").readNullable[String]
  )(CreateTaskRequest.apply _)

  implicit val updateReads: Reads[UpdateTaskRequest] = (
    (__ \ "title").readNullable[String] and
      // This allows:
      // - missing field => None
      // - "description": "null" => Some(None) (clear)
      // - "description": "x" => Some(Some("x"))
      (__ \ "description").readNullable[Option[String]] and
      (__ \ "status").readNullable[String]
  )(UpdateTaskRequest.apply _)

  implicit val taskReponseWrites: OWrites[TaskResponse] =
    Json.writes[TaskResponse]

  def toResponse(t: Task): TaskResponse =
    TaskResponse(
      id = t.id,
      title = t.title,
      description = t.description,
      status = t.status.value,
      createdAt = t.createdAt,
      updatedAt = t.updatedAt
    )
}
