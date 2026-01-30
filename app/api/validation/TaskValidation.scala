package api.validation

import api.dto.{CreateTaskRequest, UpdateTaskRequest}
import domain.TaskStatus

object TaskValidation {
  final case class ValidationError(field: String, message: String)
  final case class ValidationResult(errors: Seq[ValidationError]) {
    def isValid: Boolean = errors.isEmpty
  }

  def validateCreate(req: CreateTaskRequest): ValidationResult = {
    val title = req.title.trim
    val errs =
      Seq(
        if (title.isEmpty) Some(ValidationError("title", "must not be empty"))
        else None,
        if (title.length > 100)
          Some(ValidationError("title", "must be at most 100 charts"))
        else None,
        req.description.flatMap { d =>
          if (d.length > 500)
            Some(ValidationError("description", "must be at most 500 chars"))
          else None
        }
      ).flatten
    ValidationResult(errs)
  }

  def validateUpdate(req: UpdateTaskRequest): ValidationResult = {
    val errs =
      Seq(
        req.title.map(_.trim).flatMap { t =>
          if (t.isEmpty) Some(ValidationError("title", "must not be empty"))
          else None
        },

        req.title.flatMap { t =>
          if (t.trim.length > 100)
            Some(ValidationError("title", "must be at most 100 chars"))
          else None
        },

        req.description.flatten.flatMap { d =>
          if (d.length > 500)
            Some(ValidationError("description", "must be at most 500 chars"))
          else None
        },

        req.status.flatMap { s =>
          if (TaskStatus.fromString(s).isEmpty)
            Some(
              ValidationError(
                "status",
                s"must be one of: todo, in-progress, done"
              )
            )
          else None
        }
      ).flatten

    ValidationResult(errs)
  }
}
