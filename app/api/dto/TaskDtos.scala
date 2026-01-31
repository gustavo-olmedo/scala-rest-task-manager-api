package api.dto

import domain.Task
import play.api.libs.json._
import play.api.libs.functional.syntax._
import java.time.Instant
import java.time.format.DateTimeFormatter

final case class CreateTaskRequest(
    title: String,
    description: Option[String]
)

final case class UpdateTaskRequest(
    title: Option[String],
    description: Option[
      Option[String]
    ], // None = missing, Some(None)=clear, Some(Some(x))=set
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

  implicit val instantReads: Reads[Instant] =
    Reads.of[String].map(Instant.parse)

  implicit val instantWrites: Writes[Instant] =
    Writes.temporalWrites[Instant, DateTimeFormatter](
      DateTimeFormatter.ISO_INSTANT
    )

  implicit val instantFormat: Format[Instant] =
    Format(instantReads, instantWrites)

  implicit val createReads: Reads[CreateTaskRequest] = (
    (__ \ "title").read[String] and
      (__ \ "description").readNullable[String]
  )(CreateTaskRequest.apply _)

  private val updateDescriptionReads: Reads[Option[Option[String]]] =
    Reads { json =>
      (json \ "description") match {
        case JsDefined(JsNull) =>
          JsSuccess(Some(None))

        case JsDefined(JsString(s)) =>
          JsSuccess(Some(Some(s)))

        case JsDefined(_) =>
          JsError((__ \ "description"), "must be a string or null")

        case _: JsUndefined =>
          JsSuccess(None)
      }
    }

  implicit val updateReads: Reads[UpdateTaskRequest] = (
    (__ \ "title").readNullable[String] and
      updateDescriptionReads and
      (__ \ "status").readNullable[String]
  )(UpdateTaskRequest.apply _)

  implicit val taskResponseWrites: OWrites[TaskResponse] =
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
