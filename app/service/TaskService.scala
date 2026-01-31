package service

import api.dto.{CreateTaskRequest, UpdateTaskRequest}
import api.validation.TaskValidation
import domain.TaskStatus
import repository.{PagedResult, TaskQuery, TaskRepository}

import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

sealed trait ServiceError
object ServiceError {
  final case class Validation(errors: Seq[TaskValidation.ValidationError])
      extends ServiceError
  final case object NotFound extends ServiceError
}

@Singleton
class TaskService @Inject() (repo: TaskRepository)(implicit
    ec: ExecutionContext
) {
  def create(
      req: CreateTaskRequest
  ): Future[Either[ServiceError, domain.Task]] = {
    val vr = TaskValidation.validateCreate(req)
    if (!vr.isValid) Future.successful(Left(ServiceError.Validation(vr.errors)))
    else repo.create(req.title, req.description).map(Right(_))
  }

  def get(id: Long): Future[Option[domain.Task]] = repo.get(id)

  def update(
      id: Long,
      req: UpdateTaskRequest
  ): Future[Either[ServiceError, domain.Task]] = {
    val vr = TaskValidation.validateUpdate(req)
    if (!vr.isValid) Future.successful(Left(ServiceError.Validation(vr.errors)))
    else {
      val st = req.status.flatMap(TaskStatus.fromString)
      repo.update(id, req.title, req.description, st).map {
        case Some(updated) => Right(updated)
        case None          => Left(ServiceError.NotFound)
      }
    }
  }

  def delete(id: Long): Future[Boolean] = repo.delete(id)

  def list(
      status: Option[String],
      q: Option[String],
      page: Int,
      pageSize: Int
  ): Future[PagedResult[domain.Task]] = {
    val st = status.flatMap(TaskStatus.fromString)
    repo.list(TaskQuery(st, q, page, pageSize))
  }
}
