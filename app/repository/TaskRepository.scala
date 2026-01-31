package repository

import domain.{Task, TaskStatus}
import scala.concurrent.Future

final case class TaskQuery(
    status: Option[TaskStatus],
    q: Option[String],
    page: Int,
    pageSize: Int
)

final case class PagedResult[A](
    items: Seq[A],
    page: Int,
    pageSize: Int,
    total: Long
)

trait TaskRepository {
  def create(title: String, description: Option[String]): Future[Task]
  def get(id: Long): Future[Option[Task]]
  def update(
      id: Long,
      title: Option[String],
      description: Option[Option[String]],
      status: Option[TaskStatus]
  ): Future[Option[Task]]
  def delete(id: Long): Future[Boolean]
  def list(query: TaskQuery): Future[PagedResult[Task]]
}
