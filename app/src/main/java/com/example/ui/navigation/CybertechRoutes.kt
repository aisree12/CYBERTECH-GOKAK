package com.example.ui.navigation

object CybertechRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_PRODUCTS = "products"
    const val ROUTE_SERVICES = "services"
    const val ROUTE_TECH_UPDATES = "tech_updates"
    const val ROUTE_CONTACT = "contact"

    // Dedicated sub-destinations
    const val ROUTE_PC_BUILDER = "pc_builder"
    const val ROUTE_LAPTOPS = "laptops"
    const val ROUTE_CCTV = "cctv"
    const val ROUTE_APP_DEV = "app_dev"
    const val ROUTE_WEB_DEV = "web_dev"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_ADMIN = "admin"

    val bottomNavRoutes = setOf(
        ROUTE_HOME,
        ROUTE_PRODUCTS,
        ROUTE_SERVICES,
        ROUTE_TECH_UPDATES,
        ROUTE_CONTACT
    )
}
