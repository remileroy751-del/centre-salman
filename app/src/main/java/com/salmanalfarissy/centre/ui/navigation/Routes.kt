package com.salmanalfarissy.centre.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER_CHOICE = "register_choice"
    const val REGISTER_PARENT = "register_parent"
    const val REGISTER_STUDENT = "register_student"
    const val ADD_CHILD = "add_child/{tuteurId}"
    fun addChild(tuteurId: Long) = "add_child/$tuteurId"

    const val DASHBOARD = "dashboard"
    const val PROFILE = "profile"
    const val LEARNER_SPACE = "learner_space/{apprenantId}"
    fun learnerSpace(apprenantId: Long) = "learner_space/$apprenantId"

    const val COURSES = "courses/{apprenantId}"
    fun courses(apprenantId: Long) = "courses/$apprenantId"

    const val EVALUATION = "evaluation/{apprenantId}/{evaluationId}/{coursTitre}"
    fun evaluation(apprenantId: Long, evaluationId: Long, coursTitre: String): String {
        val encode = java.net.URLEncoder.encode(coursTitre, "UTF-8")
        return "evaluation/$apprenantId/$evaluationId/$encode"
    }

    const val NOTES = "notes/{apprenantId}"
    fun notes(apprenantId: Long) = "notes/$apprenantId"

    const val PAYMENTS = "payments/{apprenantId}"
    fun payments(apprenantId: Long) = "payments/$apprenantId"
}
