package com.example.my_money.data.models

data class Category(
    val id: String? = null,
    val name: String,
    val type: TransactionType,
    val icon: String? = null,
    val color: String? = null,
    val sortOrder: Int = 0
) {

    fun toMap(): Map<String, Any> {
        val map: MutableMap<String, Any> = mutableMapOf()

        map["name"] = name
        map["type"] = type.value
        map["sortOrder"] = sortOrder

        if (icon != null) {
            map["icon"] = icon
        } else {
            map["icon"] = ""
        }

        if (color != null) {
            map["color"] = color
        } else {
            map["color"] = ""
        }

        return map
    }

    companion object {

        fun fromMap(id: String, data: Map<String, Any>): Category {
            return Category(
                id = id,
                name = data["name"] as? String ?: "",
                type = TransactionType.fromValue(data["type"] as? String),
                icon = data["icon"] as? String,
                color = data["color"] as? String,
                sortOrder = (data["sortOrder"] as? Number)?.toInt() ?: 0
            )
        }
    }
}
