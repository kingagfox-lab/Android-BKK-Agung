package com.agung.bkk.ui

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.agung.bkk.R
import com.agung.bkk.util.ThemeHelper
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private var pagerAdapter: FragmentStateAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.initTheme(this)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rootMain = findViewById<View>(R.id.rootMain)
        val appBar = findViewById<AppBarLayout>(R.id.appBar)
        val pager = findViewById<ViewPager2>(R.id.pager)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        val btnSummary = findViewById<View>(R.id.btnSummary)
        val btnThemeToggle = findViewById<MaterialButton>(R.id.btnThemeToggle)

        val isDark = ThemeHelper.isDarkMode(this)
        btnThemeToggle?.setIconResource(if (isDark) R.drawable.ic_light_mode else R.drawable.ic_dark_mode)

        btnThemeToggle?.setOnClickListener {
            val nextDark = !ThemeHelper.isDarkMode(this)
            ThemeHelper.setDarkMode(this, nextDark)
            updateThemeUI(nextDark)
        }

        btnSummary?.setOnClickListener {
            SummaryActivity.open(this)
        }

        ViewCompat.setOnApplyWindowInsetsListener(rootMain) { _, insets ->
            val atas = insets.getInsets(
                WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout()
            ).top
            rootMain.updatePadding(top = atas)
            insets
        }

        val menuHalaman = listOf(R.id.nav_jobs, R.id.nav_news, R.id.nav_companies)

        pagerAdapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = menuHalaman.size
            override fun createFragment(position: Int): Fragment = when (position) {
                0 -> JobsFragment()
                1 -> NewsFragment()
                else -> CompaniesFragment()
            }
        }
        pager.adapter = pagerAdapter
        pager.isUserInputEnabled = false
        pager.offscreenPageLimit = menuHalaman.size

        bottomNav.setOnItemSelectedListener { item ->
            val index = menuHalaman.indexOf(item.itemId)
            if (index < 0) return@setOnItemSelectedListener false
            pager.setCurrentItem(index, false)
            appBar.setExpanded(true, true)
            true
        }

        updateThemeUI(isDark)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateThemeUI(ThemeHelper.isDarkMode(this))
    }

    private fun updateThemeUI(isDark: Boolean) {
        val rootMain = findViewById<View>(R.id.rootMain)
        val appBar = findViewById<AppBarLayout>(R.id.appBar)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        val btnThemeToggle = findViewById<MaterialButton>(R.id.btnThemeToggle)
        val btnSummary = findViewById<MaterialButton>(R.id.btnSummary)

        btnThemeToggle?.setIconResource(if (isDark) R.drawable.ic_light_mode else R.drawable.ic_dark_mode)

        rootMain?.setBackgroundColor(ContextCompat.getColor(this, R.color.bg_page))
        appBar?.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
        bottomNav?.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
        bottomNav?.itemIconTintList = ContextCompat.getColorStateList(this, R.color.nav_item_color)
        bottomNav?.itemTextColor = ContextCompat.getColorStateList(this, R.color.nav_item_color)
        btnSummary?.setTextColor(ContextCompat.getColor(this, R.color.bkk_blue))
        btnSummary?.setIconTintResource(R.color.bkk_blue)
    }
}
