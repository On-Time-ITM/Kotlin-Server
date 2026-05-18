package org.itm.ontime.presentation

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.validation.Valid
import org.assertj.core.api.Assertions.assertThat
import org.itm.ontime.application.error.GlobalExceptionHandler
import org.itm.ontime.application.error.code.UserErrorCode
import org.itm.ontime.application.error.exception.NotFoundException
import org.itm.ontime.presentation.advice.SuccessWrapper
import org.itm.ontime.presentation.dto.request.auth.SignUpRequest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@WebMvcTest(
    controllers = [
        SuccessEndpoint::class,
        DomainErrorEndpoint::class,
        ValidationEndpoint::class
    ]
)
@AutoConfigureMockMvc(addFilters = false)
@Import(SuccessWrapper::class, GlobalExceptionHandler::class)
class ApiContractRegressionTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val objectMapper: ObjectMapper
) {

    @Test
    fun `success response must keep non-empty body`() {
        val result = mockMvc.perform(get("/test/success"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.message").value("ok"))
            .andReturn()

        assertThat(result.response.contentAsString).isNotBlank()
    }

    @Test
    fun `domain exception must preserve declared status`() {
        mockMvc.perform(get("/test/domain-error"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.code").value("U001"))
    }

    @Test
    fun `invalid signup payload must be rejected with 400`() {
        val payload = SignUpRequest(
            phoneNumber = "010-1-1",
            password = "Abcd1234!",
            name = "tester"
        )

        mockMvc.perform(
            post("/test/signup-validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("COMMON_400_02"))
    }

    @Test
    fun `valid signup payload must pass validation`() {
        val payload = SignUpRequest(
            phoneNumber = "010-1234-5678",
            password = "Abcd1234!",
            name = "tester"
        )

        mockMvc.perform(
            post("/test/signup-validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.phoneNumber").value("010-1234-5678"))
    }
}

@RestController
class SuccessEndpoint {
    @GetMapping("/test/success")
    fun success(): Map<String, String> = mapOf("message" to "ok")
}

@RestController
class DomainErrorEndpoint {
    @GetMapping("/test/domain-error")
    fun fail(): String {
        throw NotFoundException(
            UserErrorCode.USER_NOT_FOUND,
            "UserId",
            UUID.fromString("00000000-0000-0000-0000-000000000001")
        )
    }
}

@RestController
@Validated
class ValidationEndpoint {
    @PostMapping("/test/signup-validate")
    fun validateSignUp(@Valid @RequestBody request: SignUpRequest): Map<String, String> {
        return mapOf("phoneNumber" to request.phoneNumber)
    }
}
