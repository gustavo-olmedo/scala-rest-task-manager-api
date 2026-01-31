package modules

import com.google.inject.AbstractModule
import repository.{InMemoryTaskRepository, TaskRepository}

class Module extends AbstractModule {
  override def configure(): Unit = {
    bind(classOf[TaskRepository]).to(classOf[InMemoryTaskRepository])
  }
}
