package controllers

import javax.inject._
import play.api.mvc._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class HealthController @Inject() (cc: ControllerComponents)(implicit
    ec: ExecutionContext
) extends AbstractController(cc) {
  def health: Action[AnyContent] = Action.async {
    Future.successful(Ok("""{"status":"ok"}""").as("application/json"))
  }
}
