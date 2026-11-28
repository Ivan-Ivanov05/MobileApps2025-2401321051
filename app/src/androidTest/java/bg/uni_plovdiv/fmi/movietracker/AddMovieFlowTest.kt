package bg.uni_plovdiv.fmi.movietracker

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import bg.uni_plovdiv.fmi.movietracker.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** UI тест на основния сценарий: добавяне на филм и показването му в списъка. */
@RunWith(AndroidJUnit4::class)
class AddMovieFlowTest {
    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun addMovie_appearsInMyList() {
        val title = "Espresso Movie ${System.currentTimeMillis()}"

        onView(withId(R.id.fabAdd)).perform(click())
        onView(withId(R.id.inputTitle)).perform(replaceText(title), closeSoftKeyboard())
        onView(withId(R.id.inputYear)).perform(replaceText("2024"), closeSoftKeyboard())
        onView(withId(R.id.buttonSave)).perform(scrollTo(), click())

        onView(withText(title)).check(matches(isDisplayed()))
    }

    @Test
    fun saveWithoutTitle_staysOnFormAndKeepsButtonVisible() {
        onView(withId(R.id.fabAdd)).perform(click())
        onView(withId(R.id.buttonSave)).perform(scrollTo(), click())
        onView(withId(R.id.inputTitle)).check(matches(isDisplayed()))
    }
}
