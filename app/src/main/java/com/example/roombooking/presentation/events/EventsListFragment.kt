package com.example.roombooking.presentation.events

import android.os.Bundle
import android.view.*
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.roombooking.R
import com.example.roombooking.data.repository.EventRepository
import com.example.roombooking.databinding.FragmentEventsListBinding
import com.example.roombooking.domain.model.Event
import com.example.roombooking.presentation.calendar.EventsAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@AndroidEntryPoint
class EventsListFragment : Fragment() {

    private var _binding: FragmentEventsListBinding? = null
    private val binding get() = _binding!!

    @Inject lateinit var eventRepository: EventRepository
    @Inject lateinit var filterHolder: EventFilterHolder

    private val shownFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEventsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = EventsAdapter { event -> openDetail(event) }
        binding.rvEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEvents.adapter = adapter

        // Кнопка «Фильтр» в тулбаре
        binding.toolbar.inflateMenu(R.menu.menu_events_list)
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_filter) {
                findNavController().navigate(R.id.filterFragment)
                true
            } else false
        }

        binding.fabAddEvent.setOnClickListener {
            findNavController().navigate(R.id.addEditEventFragment)
        }

        // Поиск по названию — часть общего фильтра
        binding.etSearch.setText(filterHolder.filter.value.query)
        binding.etSearch.doAfterTextChanged { text ->
            filterHolder.update { it.copy(query = text?.toString().orEmpty()) }
        }

        // Сброс помещения и дат (текст поиска остаётся в строке поиска)
        binding.btnFilterReset.setOnClickListener {
            filterHolder.update { it.copy(roomId = null, roomName = null, dateFrom = null, dateTo = null) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            combine(eventRepository.getAllEvents(), filterHolder.filter) { events, f ->
                events.filter { f.matches(it) } to f
            }.collect { (shown, f) ->
                adapter.submitList(shown)
                binding.tvEmpty.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
                binding.tvEmpty.text = if (f.isActive) "Ничего не найдено" else "Мероприятий пока нет"
                showSummary(f)
            }
        }
    }

    private fun showSummary(f: EventFilter) {
        val parts = mutableListOf<String>()
        f.roomName?.let { parts += "Помещение: $it" }
        val from = f.dateFrom?.let { LocalDate.parse(it).format(shownFmt) }
        val to = f.dateTo?.let { LocalDate.parse(it).format(shownFmt) }
        when {
            from != null && to != null -> parts += "с $from по $to"
            from != null -> parts += "с $from"
            to != null -> parts += "по $to"
        }
        binding.llFilterSummary.visibility = if (parts.isEmpty()) View.GONE else View.VISIBLE
        binding.tvFilterSummary.text = parts.joinToString(" · ")
    }

    private fun openDetail(event: Event) {
        val bundle = android.os.Bundle().apply { putLong("eventId", event.id) }
        findNavController().navigate(R.id.eventDetailFragment, bundle)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
