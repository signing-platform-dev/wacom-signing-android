package com.steven.dynamicformdemo.data

import kotlinx.serialization.json.Json

object FakeFormRepository {

    private val jsonParser = Json {
        ignoreUnknownKeys = true
    }

    private val customerRegistrationJson = """
    {
      "formId": "customer-registration",
      "title": "Customer Registration",
      "version": 1,
      "fields": [
        {
          "id": "fullName",
          "label": "Full Name",
          "type": "text",
          "required": true
        },
        {
          "id": "phoneNumber",
          "label": "Phone Number",
          "type": "number",
          "required": true
        },
        {
          "id": "dateOfBirth",
          "label": "Date of Birth",
          "type": "date",
          "required": true
        },
        {
          "id": "idType",
          "label": "ID Type",
          "type": "select",
          "required": true,
          "options": ["Ghana Card", "Passport", "Driver License"]
        },
        {
          "id": "comments",
          "label": "Comments",
          "type": "multiline",
          "required": false
        },
        {
          "id": "signature",
          "label": "Customer Signature",
          "type": "signature",
          "required": true
        }
      ]
    }
""".trimIndent()
    fun getCustomerRegistrationForm(): FormDefinition {
        return jsonParser.decodeFromString<FormDefinition>(customerRegistrationJson)
    }
}