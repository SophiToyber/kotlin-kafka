package com.kafkademo.domain

data class FullName(val first: String, val last: String) {
    init {
        require(first.isNotBlank()) { "first name is blank" }
        require(last.isNotBlank()) { "last name is blank" }
    }

    override fun toString(): String = "$first $last"
}
