package com.example.ui.navigation

object CompassRoutes {
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_EXPLORER = "explorer"
    const val ROUTE_ROADMAP_DETAIL = "roadmap_detail/{roadmapId}"
    const val ROUTE_BUILDER = "builder"
    const val ROUTE_TOPIC_GUIDANCE = "topic_guidance/{topicId}"
    const val ROUTE_PROFILE = "profile"

    fun roadmapDetail(roadmapId: String): String = "roadmap_detail/$roadmapId"
    fun topicGuidance(topicId: String): String = "topic_guidance/$topicId"
}
