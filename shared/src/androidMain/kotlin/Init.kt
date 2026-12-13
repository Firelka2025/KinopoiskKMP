package cinema
fun configure(context: android.content.Context) {
    cinema.db.configureDatabase(context)
    prefs = context.getSharedPreferences("filmdeck", android.content.Context.MODE_PRIVATE)
}
