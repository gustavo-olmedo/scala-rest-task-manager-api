package repository

import domain.{Task, TaskStatus}

import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import javax.inject._
import scala.concurrent.{ExecutionContext, Future}
import scala.jdk.CollectionConverters._

@Singleton
class InMemoryTaskRepository @Inject() (implicit ec: ExecutionContext)
    extends TaskRepository {
  private val idSeq = new AtomicLong(0L)
  private val store = new ConcurrentHashMap[Long, Task]()

  override def create(
      title: String,
      description: Option[String]
  ): Future[Task] = Future {
    val now = Instant.now()
    val id = idSeq.incrementAndGet()
    val t = Task(id, title.trim, description, TaskStatus.Todo, now, now)
    store.put(id, t)
    t
  }

  override def get(id: Long): Future[Option[Task]] = Future {
    Option(store.get(id))
  }

  override def update(
      id: Long,
      title: Option[String],
      description: Option[Option[String]],
      status: Option[TaskStatus]
  ): Future[Option[Task]] = Future {
    Option(store.get(id)).map { existing =>
      val now = Instant.now()
      val updated = existing.copy(
        title = title.map(_.trim).getOrElse(existing.title),
        description = description.getOrElse(existing.description),
        status = status.getOrElse(existing.status),
        updatedAt = now
      )
      store.put(id, updated)
      updated
    }
  }

  override def delete(id: Long): Future[Boolean] = Future {
    store.remove(id) != null
  }

  override def list(query: TaskQuery): Future[PagedResult[Task]] = Future {
    val all = store.values().asScala.toSeq.sortBy(_.id)

    val filtered1 = query.status match {
      case Some(st) => all.filter(_.status == st)
      case None     => all
    }

    val filtered2 = query.q match {
      case Some(term) =>
        val t = term.toLowerCase.trim
        filtered1.filter { task =>
          task.title.toLowerCase.contains(t) ||
          task.description.exists(_.toLowerCase.contains(t))
        }
      case None => filtered1
    }

    val safePage = Math.max(1, query.page)
    val safeSize = Math.min(100, Math.max(1, query.pageSize))
    val offset = (safePage - 1) * safeSize

    val paged = filtered2.slice(offset, offset + safeSize)
    PagedResult(paged, safePage, safeSize, filtered2.size.toLong)
  }

}
