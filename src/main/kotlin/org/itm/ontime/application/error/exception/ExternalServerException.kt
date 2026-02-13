package org.itm.ontime.application.error.exception

import org.itm.ontime.application.error.code.ErrorCode
import org.itm.ontime.application.error.log.LogLevel

class InternalServerException : DomainException {

    constructor(errorCode: ErrorCode) : super(errorCode)
    constructor(errorCode: ErrorCode, cause: Throwable) : super(errorCode, cause)

    // 컴포넌트와 작업 정보와 함께 생성
    constructor(errorCode: ErrorCode, component: String, operation: String) : super(errorCode) {
        withProperty("component", component)
        withProperty("operation", operation)
    }

    //상세 오류 정보와 함께 생성
    constructor(errorCode: ErrorCode, component: String, operation: String, details: Map<String, Any>) : super(errorCode) {
        withProperty("component", component)
        withProperty("operation", operation)
        withProperties(details)
    }

    fun getTraceId(): String? = properties["traceId"] as? String

    fun getComponent(): String? = properties["component"] as? String

    fun getOperation(): String? = properties["operation"] as? String

    override fun getLogLevel(): LogLevel { return LogLevel.ERROR }
}
