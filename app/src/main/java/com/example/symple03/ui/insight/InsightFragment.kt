package com.example.symple03.ui.insight

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.symple03.R
import com.example.symple03.databinding.FragmentInsightBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InsightFragment : Fragment() {

    private var _binding: FragmentInsightBinding? = null
    private val binding get() = _binding!!
    private val viewModel: InsightViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInsightBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.insights.observe(viewLifecycleOwner) { data ->
            if (data.totalCycles < 1) {
                binding.tvInsightEmpty.visibility = View.VISIBLE
                binding.layoutStats.visibility = View.GONE
            } else {
                binding.tvInsightEmpty.visibility = View.GONE
                binding.layoutStats.visibility = View.VISIBLE

                binding.tvAvgDuration.text = getString(
                    R.string.insight_days,
                    String.format("%.1f", data.averagePeriodDuration)
                )
                binding.tvAvgCycle.text = getString(
                    R.string.insight_days,
                    String.format("%.1f", data.averageCycleLength)
                )
                binding.tvTotalCycles.text = data.totalCycles.toString()

                setupChart(data.cycleLengths)
            }
        }
    }

    private fun setupChart(cycleLengths: List<Int>) {
        val chart = binding.chartCycles

        if (cycleLengths.isEmpty()) {
            chart.visibility = View.GONE
            return
        }

        chart.visibility = View.VISIBLE

        val entries = cycleLengths.reversed().mapIndexed { index, length ->
            Entry(index.toFloat(), length.toFloat())
        }

        val lineColor = ContextCompat.getColor(requireContext(), R.color.chart_line)
        val gridColor = ContextCompat.getColor(requireContext(), R.color.chart_grid)

        val dataSet = LineDataSet(entries, "").apply {
            color = lineColor
            lineWidth = 2.5f
            setCircleColor(lineColor)
            circleRadius = 4f
            setDrawCircleHole(true)
            circleHoleRadius = 2f
            setDrawValues(true)
            valueTextSize = 10f
            valueTextColor = lineColor
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return value.toInt().toString()
                }
            }
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            setFillColor(ContextCompat.getColor(requireContext(), R.color.pink_prediction))
            fillAlpha = 100
        }

        chart.apply {
            data = LineData(dataSet)
            description.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(false)
            setScaleEnabled(false)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                this.gridColor = gridColor
                textColor = ContextCompat.getColor(requireContext(), R.color.text_hint)
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return "S${value.toInt() + 1}"
                    }
                }
            }

            axisLeft.apply {
                setDrawGridLines(true)
                this.gridColor = gridColor
                textColor = ContextCompat.getColor(requireContext(), R.color.text_hint)
            }

            axisRight.isEnabled = false
            setExtraOffsets(8f, 8f, 8f, 8f)
            animateX(500)
            invalidate()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadInsights()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
