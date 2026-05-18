package org.itm.ontime.application.error.exception

import org.itm.ontime.application.error.log.LogLevel
import org.itm.ontime.application.error.code.ErrorCode

class ConflictException : DomainException {

    constructor(errorCode: ErrorCode) : super(errorCode)
    constructor(errorCode: ErrorCode, customMessage: String) : super(errorCode, customMessage)
    constructor(errorCode: ErrorCode, cause: Throwable) : super(errorCode, cause)

    // 해당 리소스 정보와 함께 생성
    constructor(errorCode: ErrorCode, conflictResource: String, conflictValue: Any) : super(errorCode) {
        withProperty("conflictResource", conflictResource)
        withProperty("conflictValue", conflictValue)
    }

    // 충돌 정보와 함께 생성
    constructor(errorCode: ErrorCode, currentState: String, requestedState: String) : super(errorCode) {
        withProperty("currentState", currentState)
        withProperty("requestedState", requestedState)
    }

    // 중복 리소스 정보와 함께 생성
    constructor(errorCode: ErrorCode, resourceType: String, duplicateField: String, duplicateValue: Any) : super(errorCode) {
        withProperty("resourceType", resourceType)
        withProperty("duplicateField", duplicateField)
        withProperty("duplicateValue", duplicateValue)
    }

    override fun getLogLevel(): LogLevel = LogLevel.WARN

    fun getConflictResource(): String? = properties["conflictResource"] as? String

    fun getCurrentState(): String? = properties["currentState"] as? String

    fun getRequestedState(): String? = properties["requestedState"] as? String

}
