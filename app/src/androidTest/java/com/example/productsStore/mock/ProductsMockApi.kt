package com.example.productsStore.mock

import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest

object ProductsMockApi {

    const val PRODUCT_WITH_IMAGE_ID = 1L
    const val PRODUCT_WITHOUT_IMAGE_ID = 2L
    const val CART_PRODUCT_A_ID = 3L
    const val CART_PRODUCT_B_ID = 4L

    val titles: Map<Long, String> = mapOf(
        PRODUCT_WITH_IMAGE_ID to "Mascara Lash Princess",
        PRODUCT_WITHOUT_IMAGE_ID to "Eyeshadow Palette",
        CART_PRODUCT_A_ID to "Powder Canister",
        CART_PRODUCT_B_ID to "Red Lipstick",
    )

    private val LIST_JSON = """
        {
          "products": [
            {"id":1,"title":"Mascara Lash Princess","price":9.99,"brand":"Essence"},
            {"id":2,"title":"Eyeshadow Palette","price":19.99,"brand":"Glamour"},
            {"id":3,"title":"Powder Canister","price":14.99,"brand":"Velvet"},
            {"id":4,"title":"Red Lipstick","price":12.99,"brand":"Chic"}
          ],
          "total": 4,
          "skip": 0,
          "limit": 4
        }
    """.trimIndent()

    fun dispatcher(baseUrl: () -> String): Dispatcher = object : Dispatcher() {
        override fun dispatch(request: RecordedRequest): MockResponse {
            val path = request.path.orEmpty()
            return when {
                path.startsWith("/products/") -> {
                    val id = path.removePrefix("/products/").substringBefore("?").toLongOrNull()
                    if (id == null) notFound() else ok(detailJson(id, baseUrl()))
                }

                path.startsWith("/products") -> ok(LIST_JSON)

                path.startsWith("/thumb/") -> MockResponse().setResponseCode(200)

                else -> notFound()
            }
        }
    }

    private fun detailJson(id: Long, baseUrl: String): String {
        val title = titles[id] ?: "Product $id"
        val thumbnail = if (id == PRODUCT_WITHOUT_IMAGE_ID) "" else "${baseUrl}thumb/$id.png"
        return """
            {
              "id": $id,
              "title": "$title",
              "description": "Description for $title",
              "rating": 4.5,
              "price": 9.99,
              "weight": 2.0,
              "availabilityStatus": "In Stock",
              "warrantyInformation": "1 month warranty",
              "thumbnail": "$thumbnail"
            }
        """.trimIndent()
    }

    private fun ok(body: String): MockResponse =
        MockResponse().setResponseCode(200).setBody(body)

    private fun notFound(): MockResponse =
        MockResponse().setResponseCode(404).setBody("""{"message":"Not found"}""")
}
