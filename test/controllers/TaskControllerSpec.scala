package controllers

import org.scalatestplus.play._
import org.scalatestplus.play.guice.GuiceOneAppPerTest
import play.api.test._
import play.api.test.Helpers._

class TaskControllerSpec extends PlaySpec with GuiceOneAppPerTest {

  "Task API" should {

    "create and fetch a task" in {
      val createReq = FakeRequest(POST, "/tasks")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(
          play.api.libs.json.Json
            .parse("""{"title":"Test task","description":"hello"}""")
        )

      val createRes = route(app, createReq).get
      status(createRes) mustBe CREATED

      val json = contentAsJson(createRes)
      val id = (json \ "id").as[Long]

      val getRes = route(app, FakeRequest(GET, s"/tasks/$id")).get
      status(getRes) mustBe OK
    }

    "validate title on create" in {
      val req = FakeRequest(POST, "/tasks")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(play.api.libs.json.Json.parse("""{"title":"   "}"""))

      val res = route(app, req).get
      status(res) mustBe BAD_REQUEST
    }

    "support pagination" in {
      val res = route(app, FakeRequest(GET, "/tasks?page=1&pageSize=5")).get
      status(res) mustBe OK
    }
  }
}
