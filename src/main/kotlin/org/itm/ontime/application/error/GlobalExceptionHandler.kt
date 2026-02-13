package org.itm.ontime.application.error

import com.fasterxml.jackson.core.JsonParseException
import com.fasterxml.jackson.databind.JsonMappingException
import com.fasterxml.jackson.databind.exc.MismatchedInputException
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.itm.ontime.application.error.code.CommonErrorCode
import org.itm.ontime.application.error.exception.DomainException
import org.itm.ontime.application.error.log.DefaultLoggingStrategy
import org.itm.ontime.application.error.log.LoggingStrategy
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.ProblemDetail
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.validation.BindException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
class GlobalExceptionHandler(
    private val logger: LoggingStrategy = DefaultLoggingStrategy()
) {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun onInvalidBody(ex: MethodArgumentNotValidException, request: HttpServletRequest): ProblemDetail {
        val errors = ex.bindingResult.fieldErrors.map { fe: FieldError ->
            mapOf(
                "field" to fe.field,
                "rejected" to (fe.rejectedValue ?: ""),
                "message" to (fe.defaultMessage ?: "")
            )
        }

        val pd = CommonErrorCode.VALIDATION_FAILED.toProblemDetail(request)
        pd.setProperty("errors", errors)
        logger.log(ex, request)
        return pd
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun onBodyError(ex: HttpMessageNotReadableException, request: HttpServletRequest): ProblemDetail {
        val hint = when (val cause = ex.mostSpecificCause) {
            is MismatchedInputException -> {
                val path = cause.path.joinToString(".") { ref: JsonMappingException.Reference ->
                    ref.fieldName ?: "[${ref.index}]"
                }
                "필드 '$path' 타입이 올바르지 않습니다."
            }
            is JsonParseException -> "JSON 문법 오류: ${cause.originalMessage}"
            else -> ex.message ?: "요청 본문을 읽을 수 없습니다."
        }

        logger.log(ex, request, "Malformed JSON: {$hint}")
        return CommonErrorCode.MALFORMED_JSON.toProblemDetail(request)
    }

    @ExceptionHandler(BindException::class)
    fun onBind(ex: BindException, request: HttpServletRequest): ProblemDetail {
        val errors = ex.fieldErrors.map { fe: FieldError ->
            mapOf(
                "field" to fe.field,
                "rejected" to (fe.rejectedValue ?: ""),
                "message" to (fe.defaultMessage ?: "")
            )
        }

        val pd = CommonErrorCode.VALIDATION_FAILED
            .toProblemDetail(request, "요청 바인딩에 실패했습니다.")
        pd.setProperty("errors", errors)

        logger.log(ex, request,"Bind failed: {$errors}")
        return pd
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun onConstraintViolation(ex: ConstraintViolationException, request: HttpServletRequest): ProblemDetail {
        val violations = ex.constraintViolations.associate { v ->
            v.propertyPath.toString() to v.message
        }

        logger.log(ex, request)
        return CommonErrorCode.BAD_REQUEST.toProblemDetail(request, null, violations)
    }

    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun onMissingParam(ex: MissingServletRequestParameterException, request: HttpServletRequest): ProblemDetail {
        val errors = listOf(
            mapOf(
                "param" to ex.parameterName,
                "requiredType" to (ex.parameterType)
            )
        )
        logger.log(ex, request,"Missing request param: {$errors}")
        return CommonErrorCode.BAD_REQUEST
            .toProblemDetail(request, "필수 파라미터가 누락되었습니다.", mapOf("errors" to errors))
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun onTypeMismatch(ex: MethodArgumentTypeMismatchException, request: HttpServletRequest): ProblemDetail {
        logger.log(ex, request)
        return CommonErrorCode.VALIDATION_FAILED.toProblemDetail(
            request,
            null,
            mapOf(
                "param" to ex.name,
                "value" to (ex.value?.toString() ?: "null"),
                "requiredType" to (ex.requiredType?.name ?: "unknown")
            )
        )
    }

    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun onMaxUpload(ex: MaxUploadSizeExceededException, request: HttpServletRequest): ProblemDetail {
        logger.log(ex, request)
        return CommonErrorCode.PAYLOAD_TOO_LARGE.toProblemDetail(request)
    }

    @ExceptionHandler(AccessDeniedException::class)
    fun onAccessDenied(ex: AccessDeniedException, request: HttpServletRequest): ProblemDetail {
        logger.log(ex, request)
        return CommonErrorCode.FORBIDDEN.toProblemDetail(request)
    }

    @ExceptionHandler(AuthenticationException::class)
    fun onAuth(ex: AuthenticationException, request: HttpServletRequest): ProblemDetail {
        logger.log(ex, request)
        return CommonErrorCode.UNAUTHORIZED.toProblemDetail(request)
    }

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun onDataIntegrity(ex: DataIntegrityViolationException, request: HttpServletRequest): ProblemDetail {
        logger.log(ex, request)
        return CommonErrorCode.BAD_REQUEST.toProblemDetail(request)
    }

    @ExceptionHandler(DomainException::class)
    fun onDomain(ex: DomainException, request: HttpServletRequest): ProblemDetail {
        logger.log(ex, request)
        return ex.body
    }

    @ExceptionHandler(Exception::class)
    fun onUnHandled(ex: Exception, request: HttpServletRequest): ProblemDetail {
        logger.log(ex, request)
        return CommonErrorCode.INTERNAL_ERROR.toProblemDetail(request, ex.message)
    }

}
