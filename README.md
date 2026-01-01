# FocusFlow (心流番茄)

**一个温柔、极简且支持“心流模式”的番茄钟 App**
A minimalist Pomodoro timer with "Flow Mode" and gentle encouragement.

---

## 📖 简介 (Introduction)

**FocusFlow** 是基于开源项目 [Tomato](https://github.com/nsh07/Tomato) 二次开发的专注计时应用。

我们保留了原版极简的设计风格，针对深度工作者和需要情感支持的用户进行了核心改进。新增的 **“心流模式” (Flow Mode)** 允许正向计时，不再打断你的灵感爆发；同时内置了 **“温柔鼓励”** 系统，在每一次休息和专注结束时，给予你最温暖的陪伴；**“标签系统”**帮你轻松归类任务

**FocusFlow** is a fork of the [Tomato](https://github.com/nsh07/Tomato) app. It introduces a new **Flow Mode** for deep work sessions without time limits and a **Gentle Motivation** system that provides encouraging quotes to keep you going.

## ✨ 核心亮点 (Key Features)

### 1. ♾️ 心流模式 (Flow Mode)
并不是所有任务都适合倒计时。当你进入“心流”状态时，时间的限制反而是一种打扰。
* **正向计时**：从 0 开始记录你的专注时长。
* **无限专注**：没有强制的结束铃声，直到你主动点击完成。
* **无缝切换**：点击左上角的 `∞` 按钮，一键在“番茄钟”和“心流模式”间切换。

### 2. 💌 温柔鼓励 (Gentle Motivation)
这是 FocusFlow 最具温度的功能。我们重写了反馈系统：
* **专注结束时**：提醒你“休息是为了走更长远的路”。
* **休息结束时**：鼓励你“带着轻松的心情，慢慢回到学习节奏”。
* 无论是前台弹窗还是后台通知，温暖的话语始终相伴。

### 3. 📊 专业的统计与汉化 (Enhanced Stats & Localization)
* **更地道的中文**：修正了原版中生硬的机翻（如将“对焦-破坏比”修正为“专注/休息比例”）。
* **数据统计**：完美兼容心流模式的数据，所有时长均计入历史统计与热力图。

## 🛠️ 技术栈 (Tech Stack)

* **Language**: Kotlin
* **UI Toolkit**: Jetpack Compose (Material 3)
* **Architecture**: MVVM
* **Database**: Room
* **Asynchronous**: Coroutines & Flow

## 📥 下载与安装 (Download)

你可以直接 clone 本仓库代码并在 Android Studio 中编译运行或者在首页直接下载apk：

```bash
git clone [https://github.com/RMrssm/Mobile-Development-Final-Term-Project.git](https://github.com/RMrssm/Mobile-Development-Final-Term-Project.git)

apk名称为：app-foss-debug.apk
```

## 🙏 致谢 (Acknowledgements)

本项目基于 **Nishant Mishra** 开发的 **Tomato** 项目进行修改。感谢原作者的开源精神！ This project is based on **Tomato** by **Nishant Mishra**. Huge thanks for the open-source contribution!

- Original Repository: [nsh07/Tomato](https://github.com/nsh07/Tomato)
