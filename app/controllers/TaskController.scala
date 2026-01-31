package controllers

import api.dto.{CreateTaskRequest, UpdateTaskRequest, TaskJson}
import play.api.libs.json._
import play.api.mvc._
import service.{ServiceError, TaskService}

import javax.inject._
import scala.concurrent.{ExecutionContext, Future}
import java.util.concurrent.Future
import java.util.concurrent.Future

@Singleton
class TaskController @Inject() (cc: ControllerComponents, service: TaskService)(
    implicit ec: ExecutionContext
) extends AbstractController(cc) {

  private def badRequestJson(errors: Seq[(String, String)]) =
    BadRequest(
      Json.obj(
        "error" -> "valiation_failed",
        "details" -> errors.map { case (f, m) =>
          Json.obj("field" -> f, "message" -> m)
        }
      )
    )

  def create: Action[JsValue] = Action.async(parse.json) { request =>
    request.body
      .validate[CreateTaskRequest](TaskJson.createReads)
      .fold(
        invalid =>
          Future.successful(
            BadRequest(
              Json.obj(
                "error" -> "invalid_json",
                "details" -> JsError.toJson(invalid)
              )
            )
          ),
        dto =>
          service.create(dto).map {
            case Right(task) => Created(Json.toJson(TaskJson.toResponse(task)))
            case Left(ServiceError.Validation(errs)) =>
              badRequestJson(errs.map(e => e.field -> e.message))
            case Left(_) =>
              InternalServerError(Json.obj("error" -> "unexpected"))
          }
      )
  }

  def get(id: Long): Action[AnyContent] = Action.async {
    service.get(id).map {
      case Some(task) => Ok(Json.toJson(TaskJson.toResponse(task)))
      case None       => NotFound(Json.obj("error" -> "not_found"))
    }
  }

  def update(id: Long): Action[JsValue] = Action.async(parse.json) { request =>
    request.body
      .validate[UpdateTaskRequest](TaskJson.updateReads)
      .fold(
        invalid =>
          Future.successful(
            BadRequest(
              Json.obj(
                "error" -> "invalid_json",
                "details" -> JsError.toJson(invalid)
              )
            )
          ),
        dto =>
          service.update(id, dto).map {
            case Right(task) => Ok(Json.toJson(TaskJson.toResponse(task)))
            case Left(ServiceError.Validation(errs)) =>
              badRequestJson(errs.map(e => e.field -> e.message))
            case Left(ServiceError.NotFound) =>
              NotFound(Json.obj("error" -> "not_found"))
          }
      )
  }

  def delete(id: Long): Action[AnyContent] = Action.async {
    service.delete(id).map {
      case true  => NoContent
      case false => NotFound(Json.obj("error" -> "not_found"))
    }
  }

  def list: Action[AnyContent] = Action.async { request =>
    val status = request.getQueryString("status")
    val q = request.getQueryString("q")

    val page = request
      .getQueryString("page")
      .flatMap(s => scala.util.Try(s.toInt).toOption)
      .getOrElse(1)
    val pageSize = request
      .getQueryString("pageSize")
      .flatMap(s => scala.util.Try(s.toInt).toOption)
      .getOrElse(20)

    service.list(status, q, page, pageSize).map { result =>
      Ok(
        Json.obj(
          "page" -> result.page,
          "pageSize" -> result.pageSize,
          "total" -> result.total,
          "items" -> result.items.map(t => Json.toJson(TaskJson.toResponse(t)))
        )
      )
    }
  }
}
