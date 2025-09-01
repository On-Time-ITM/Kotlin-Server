package org.itm.ontime.presentation.advice

import org.itm.ontime.presentation.annotation.NoWrap
import org.itm.ontime.presentation.dto.response.common.CommonResponse
import org.springframework.core.MethodParameter
import org.springframework.core.Ordered
import org.springframework.core.annotation.AnnotationUtils
import org.springframework.core.annotation.Order
import org.springframework.core.io.Resource
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.http.server.ServerHttpRequest
import org.springframework.http.server.ServerHttpResponse
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody


@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
class SuccessWrapper : ResponseBodyAdvice<Any> {
    override fun supports(
        returnType: MethodParameter,
        converterType: Class<out HttpMessageConverter<*>>)
    : Boolean {
        val noWrap : Boolean = AnnotationUtils.findAnnotation(returnType.containingClass, NoWrap::class.java) != null
                || AnnotationUtils.findAnnotation(returnType.method!!, NoWrap::class.java) != null
        if (noWrap) { return false }

        val parameterType = returnType.parameterType
        if (parameterType == Void::class.java || parameterType == Void.TYPE) { return false }

        return !CommonResponse::class.java.isAssignableFrom(parameterType)
    }

    override fun beforeBodyWrite(
        body: Any?,
        returnType: MethodParameter,
        selectedContentType: MediaType,
        selectedConverterType: Class<out HttpMessageConverter<*>>,
        request: ServerHttpRequest,
        response: ServerHttpResponse
    ): Any? {
        if (body == null || body.javaClass != Void::class.java) { return null }

        if (!MediaType.APPLICATION_JSON.includes(selectedContentType)) { return null }

        if (body is ProblemDetail) { return body; }

        if (body is Resource || body is StreamingResponseBody
            || body is ResponseBodyEmitter || body is SseEmitter) {
            return body
        }

        if (body is CommonResponse) { return body }

        return CommonResponse.success(body)
    }
}