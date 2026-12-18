package com.example.roombooking.presentation.events

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.*
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.roombooking.data.repository.RoomRepository
import com.example.roombooking.databinding.FragmentFilterBinding
import com.example.roombooking.domain.model.Room
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@AndroidEntryPoint
class FilterFragment : Fragment() {

    private var _binding: FragmentFilterBinding? = null
    private val binding get() = _binding!!

    @Inject lateinit var filterHolder: EventFilterHolder
    @Inject lateinit var roomRepository: RoomRepository

    private var rooms: List<Room> = emptyList()
    private var dateFrom: LocalDate? = null
    private var dateTo: LocalDate? = null
    private val shownFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFilterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val current = filterHolder.filter.value
        dateFrom = current.dateFrom?.let { LocalDate.parse(it) }
        dateTo = current.dateTo?.let { LocalDate.parse(it) }

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.etQuery.setText(current.query)
        showDates()
        loadRooms(current.roomId)

        binding.etDateFrom.setOnClickListener { pickDate(dateFrom) { dateFrom = it; showDates() } }
        binding.etDateTo.setOnClickListener { pickDate(dateTo) { dateTo = it; showDates() } }
        // Крестик в поле даты очищает дату
        binding.tilDateFrom.setEndIconOnClickListener { dateFrom = null; showDates() }
        binding.tilDateTo.setEndIconOnClickListener { dateTo = null; showDates() }

        binding.btnApply.setOnClickListener { applyFilter() }
        binding.btnReset.setOnClickListener {
            filterHolder.reset()
            findNavController().navigateUp()
        }
    }

    private fun loadRooms(selectedRoomId: Long?) {
        viewLifecycleOwner.lifecycleScope.launch {
            rooms = roomRepository.getAllRooms().first()
            val names = listOf("Все помещения") + rooms.map { it.name }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerRoom.adapter = adapter
            val index = rooms.indexOfFirst { it.id == selectedRoomId }
            binding.spinnerRoom.setSelection(if (index >= 0) index + 1 else 0)
        }
    }

    private fun applyFilter() {
        val from = dateFrom
        val to = dateTo
        if (from != null && to != null && from.isAfter(to)) {
            Toast.makeText(requireContext(), "Дата «с» позже даты «по»", Toast.LENGTH_SHORT).show()
            return
        }
        val pos = binding.spinnerRoom.selectedItemPosition
        val room = if (pos > 0) rooms.getOrNull(pos - 1) else null
        filterHolder.set(
            EventFilter(
                query = binding.etQuery.text.toString().trim(),
                roomId = room?.id,
                roomName = room?.name,
                dateFrom = from?.toString(),
                dateTo = to?.toString()
            )
        )
        findNavController().navigateUp()
    }

    private fun showDates() {
        binding.etDateFrom.setText(dateFrom?.format(shownFmt) ?: "")
        binding.etDateTo.setText(dateTo?.format(shownFmt) ?: "")
    }

    private fun pickDate(initial: LocalDate?, onPicked: (LocalDate) -> Unit) {
        val d = initial ?: LocalDate.now()
        DatePickerDialog(
            requireContext(),
            { _, y, m, day -> onPicked(LocalDate.of(y, m + 1, day)) },
            d.year, d.monthValue - 1, d.dayOfMonth
        ).show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
