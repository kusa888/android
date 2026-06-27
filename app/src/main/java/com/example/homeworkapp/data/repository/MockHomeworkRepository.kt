package com.example.homeworkapp.data.repository

import com.example.homeworkapp.data.model.Homework
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class MockHomeworkRepository : HomeworkRepository() {

    private var mockHomeworkList = mutableListOf(
        Homework(
            id = 1,
            title = "Android 开发基础作业",
            content = "请完成 Android Activity 和 Fragment 的生命周期学习，并编写一个简单的示例程序。要求包含：1. Activity 的创建和销毁 2. Fragment 的动态添加和移除 3. 数据在 Activity 和 Fragment 之间传递",
            imageUrl = "https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=800&h=400&fit=crop",
            createTime = System.currentTimeMillis() - 86400000
        ),
        Homework(
            id = 2,
            title = "MVVM 架构实践",
            content = "使用 MVVM 架构实现一个简单的待办事项应用。需要包含：1. ViewModel 管理数据状态 2. LiveData 观察数据变化 3. Repository 处理数据逻辑",
            imageUrl = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=800&h=400&fit=crop",
            createTime = System.currentTimeMillis() - 172800000
        ),
        Homework(
            id = 3,
            title = "网络请求实战",
            content = "使用 Retrofit + OkHttp 实现网络请求。要求：1. 配置拦截器添加请求头 2. 实现 GET 和 POST 请求 3. 处理网络异常",
            imageUrl = null,
            createTime = System.currentTimeMillis() - 259200000
        ),
        Homework(
            id = 4,
            title = "RecyclerView 性能优化",
            content = "学习 RecyclerView 的性能优化技巧，包括：1. 使用 DiffUtil 进行增量更新 2. 实现 ViewHolder 模式 3. 图片加载优化",
            imageUrl = "https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800&h=400&fit=crop",
            createTime = System.currentTimeMillis() - 345600000
        ),
        Homework(
            id = 5,
            title = "数据库操作",
            content = "使用 Room 数据库实现本地数据存储。包含：1. 创建实体类 2. 实现 DAO 接口 3. 完成增删改查操作",
            imageUrl = null,
            createTime = System.currentTimeMillis() - 432000000
        )
    )

    private var nextId = 6

    override suspend fun getHomeworkList(): Result<List<Homework>> = withContext(Dispatchers.IO) {
        kotlinx.coroutines.delay(800)
        Result.success(mockHomeworkList.toList())
    }

    override suspend fun submitHomework(homework: Homework): Result<Homework> = withContext(Dispatchers.IO) {
        kotlinx.coroutines.delay(500)
        val newHomework = homework.copy(
            id = nextId++,
            createTime = System.currentTimeMillis()
        )
        mockHomeworkList.add(0, newHomework)
        Result.success(newHomework)
    }

    override suspend fun uploadImage(file: File): Result<String> = withContext(Dispatchers.IO) {
        kotlinx.coroutines.delay(1000)
        Result.success("https://images.unsplash.com/photo-1518770660439-4636190af475?w=800&h=400&fit=crop")
    }

    override suspend fun deleteHomework(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        kotlinx.coroutines.delay(300)
        val removed = mockHomeworkList.removeIf { it.id == id }
        if (removed) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("作业不存在"))
        }
    }
}
