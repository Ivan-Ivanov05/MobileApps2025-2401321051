package bg.uni_plovdiv.fmi.movietracker.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import bg.uni_plovdiv.fmi.movietracker.R
import bg.uni_plovdiv.fmi.movietracker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val navHost = supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHost.navController
        appBarConfiguration = AppBarConfiguration(setOf(R.id.myListFragment, R.id.searchFragment))
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNav.setupWithNavController(navController)
        applyWindowInsets()
    }

    /**
     * Edge-to-edge (задължително от Android 15): отстъпите за системните ленти и клавиатурата се
     * прилагат ръчно. Иначе BottomNavigationView се разтяга до височината на клавиатурата и
     * закрива формата. Докато клавиатурата е отворена, долното меню се скрива.
     */
    private fun applyWindowInsets() {
        val navHostBottomPadding = binding.navHostFragment.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            val imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            root.updatePadding(
                left = bars.left,
                top = bars.top,
                right = bars.right,
                bottom = if (imeVisible) maxOf(imeBottom, bars.bottom) else bars.bottom,
            )
            binding.bottomNav.isVisible = !imeVisible
            binding.navHostFragment.updatePadding(bottom = if (imeVisible) 0 else navHostBottomPadding)
            WindowInsetsCompat.CONSUMED
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        // Стрелката „назад“ в лентата минава през същата логика като системния бутон,
        // за да може формата да попита за незапазени промени.
        if (navController.previousBackStackEntry != null && onBackPressedDispatcher.hasEnabledCallbacks()) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}
