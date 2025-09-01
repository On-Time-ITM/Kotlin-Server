package org.itm.ontime.presentation.dto.response.common

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class CommonResponse(
    val success: Boolean,
    val data: Any,
    val message: String? = null,
    val timestamp: String? = null
) {
    companion object {

        fun success(data: Any) : CommonResponse = CommonResponse(success = true, data = data)

        fun success(data: Any, message: String) : CommonResponse = CommonResponse(success = true, data = data, message)
    }
}
