plugins { //
    alias(libs.plugins.javiersc.hubdle)
}

hubdle {
    config {
        analysis()
        documentation { //
            api()
            changelog()
            readme { //
                badges()
            }
            site()
        }
    }
}
