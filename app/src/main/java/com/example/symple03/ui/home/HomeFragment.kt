package com.example.symple03.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.symple03.R
import com.example.symple03.data.repository.MenstrualRepository
import com.example.symple03.databinding.FragmentHomeBinding
import com.example.symple03.utils.WorkManagerScheduler
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.CalendarMonth
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.MonthScrollListener
import com.kizitonwose.calendar.view.ViewContainer
import dagger.hilt.android.AndroidEntryPoint
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    @Inject
    lateinit var workManagerScheduler: WorkManagerScheduler

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private var activeDates = setOf<LocalDate>()
    private var predictedDates = setOf<LocalDate>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCalendar()
        setupObservers()
        setupButtons()
    }

    private fun setupCalendar() {
        val currentMonth = YearMonth.now()
        val startMonth = currentMonth.minusMonths(12)
        val endMonth = currentMonth.plusMonths(12)
        val daysOfWeek = daysOfWeek(firstDayOfWeek = DayOfWeek.MONDAY)

        binding.calendarView.setup(startMonth, endMonth, daysOfWeek.first())
        binding.calendarView.scrollToMonth(currentMonth)

        binding.calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data
                val tvDay = container.tvDay
                tvDay.text = data.date.dayOfMonth.toString()

                if (data.position != DayPosition.MonthDate) {
                    tvDay.alpha = 0.3f
                    tvDay.background = null
                    return
                }

                tvDay.alpha = 1f
                val date = data.date

                when {
                    activeDates.contains(date) -> {
                        tvDay.setBackgroundResource(R.drawable.bg_calendar_active)
                        tvDay.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_on_pink))
                    }
                    predictedDates.contains(date) -> {
                        tvDay.setBackgroundResource(R.drawable.bg_calendar_prediction)
                        tvDay.setTextColor(ContextCompat.getColor(requireContext(), R.color.pink_accent))
                    }
                    date == LocalDate.now() -> {
                        tvDay.setBackgroundResource(R.drawable.bg_calendar_today)
                        tvDay.setTextColor(ContextCompat.getColor(requireContext(), R.color.pink_accent))
                    }
                    else -> {
                        tvDay.background = null
                        tvDay.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
                    }
                }
            }
        }

        binding.calendarView.monthScrollListener = object : MonthScrollListener {
            override fun invoke(month: CalendarMonth) {
                val title = month.yearMonth.format(
                    DateTimeFormatter.ofPattern("MMMM yyyy", Locale("id", "ID"))
                )
                binding.tvMonthTitle.text = title.replaceFirstChar { it.uppercase() }
            }
        }

        // Set initial title
        val title = currentMonth.format(
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale("id", "ID"))
        )
        binding.tvMonthTitle.text = title.replaceFirstChar { it.uppercase() }
    }

    private fun setupObservers() {
        viewModel.monthDays.observe(viewLifecycleOwner) { days ->
            activeDates = days.map { LocalDate.parse(it.date, dateFormatter) }.toSet()
            binding.calendarView.notifyCalendarChanged()
        }

        viewModel.predictedDates.observe(viewLifecycleOwner) { dates ->
            predictedDates = dates.toSet()
            binding.calendarView.notifyCalendarChanged()
        }

        viewModel.username.observe(viewLifecycleOwner) { name ->
            binding.tvGreeting.text = if (name.isNotEmpty()) {
                getString(R.string.home_greeting, name)
            } else {
                getString(R.string.home_greeting_default)
            }
        }

        viewModel.todaySignedIn.observe(viewLifecycleOwner) { signedIn ->
            if (signedIn) {
                binding.btnSignIn.text = getString(R.string.home_signed_in_today)
                binding.btnSignIn.alpha = 0.7f
            } else {
                binding.btnSignIn.text = getString(R.string.home_sign_in_button)
                binding.btnSignIn.alpha = 1f
            }
        }

        viewModel.cycleSummary.observe(viewLifecycleOwner) { summary ->
            if (!summary.hasData) {
                binding.tvCycleStatus.text = getString(R.string.home_no_data)
                binding.tvDaysInfo.visibility = View.GONE
            } else {
                summary.currentCycleDay?.let { day ->
                    binding.tvCycleStatus.text = getString(R.string.home_current_cycle_day, day)
                }
                summary.daysSinceLastPeriod?.let { days ->
                    binding.tvDaysInfo.text = getString(R.string.home_days_since_last, days)
                    binding.tvDaysInfo.visibility = View.VISIBLE
                }
            }
        }

        viewModel.signInResult.observe(viewLifecycleOwner) {
            // Reschedule workers after sign-in
            workManagerScheduler.scheduleAll()
        }
    }

    private fun setupButtons() {
        binding.btnSignIn.setOnClickListener {
            viewModel.signInToday()
        }

        binding.btnPrevMonth.setOnClickListener {
            viewModel.previousMonth()
            viewModel.currentMonth.value?.let { month ->
                binding.calendarView.scrollToMonth(month)
            }
        }

        binding.btnNextMonth.setOnClickListener {
            viewModel.nextMonth()
            viewModel.currentMonth.value?.let { month ->
                binding.calendarView.scrollToMonth(month)
            }
        }
    }

    inner class DayViewContainer(view: View) : ViewContainer(view) {
        val tvDay: TextView = view.findViewById(R.id.tv_calendar_day)
        var day: CalendarDay? = null

        init {
            view.setOnClickListener {
                day?.let { d ->
                    if (d.position == DayPosition.MonthDate) {
                        viewModel.signInDay(d.date)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadCurrentMonth()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
