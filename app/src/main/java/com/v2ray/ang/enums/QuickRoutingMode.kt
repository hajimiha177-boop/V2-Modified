package com.v2ray.ang.enums

enum class QuickRoutingMode(val storageValue: String) {
    DIRECT("direct"),
    GLOBAL("global"),
    RULES("rules");

    companion object {
        fun fromStorageValue(value: String?): QuickRoutingMode =
            entries.firstOrNull { it.storageValue == value } ?: RULES
    }
}
