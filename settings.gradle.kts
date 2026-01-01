/*
 * Copyright (c) 2025 Nishant Mishra
 *
 * This file is part of Tomato - a minimalist pomodoro timer for Android.
 *
 * Tomato is free software: you can redistribute it and/or modify it under the terms of the GNU
 * General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * Tomato is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even
 * the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with Tomato.
 * If not, see <https://www.gnu.org/licenses/>.
 */

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 1. 先尝试阿里云 (速度快)
        //maven { url = uri("https://maven.aliyun.com/repository/public") }
        //maven { url = uri("https://maven.aliyun.com/repository/google") }
        //maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }

        // 2. 阿里云找不到时，回退到官方源 (补全缺失文件) <--- 这一步是关键！
        google()
        mavenCentral()

        // 3. 其他源
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "Tomato"
include(":app")
include(":baselineprofile")
