package com.example.pokedex

import android.os.Bundle
import android.view.View
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentContainerView
import androidx.navigation.fragment.NavHostFragment

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = FragmentContainerView(this).apply {
            id = R.id.nav_host_container
        }

        setContentView(container)

        if (savedInstanceState == null) {

            val navHostFragment = NavHostFragment.create(
                R.navigation.nav_graph
            )

            supportFragmentManager
                .beginTransaction()
                .replace(container.id, navHostFragment)
                .setPrimaryNavigationFragment(navHostFragment)
                .commit()
        }
    }
}