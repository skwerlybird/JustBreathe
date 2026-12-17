package com.justbreathe.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform