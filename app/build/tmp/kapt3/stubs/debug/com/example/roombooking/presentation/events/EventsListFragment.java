package com.example.roombooking.presentation.events;

@dagger.hilt.android.AndroidEntryPoint()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J$\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0016J\b\u0010\u001f\u001a\u00020 H\u0016J\u001a\u0010!\u001a\u00020 2\u0006\u0010\"\u001a\u00020\u00182\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0016J\u0010\u0010#\u001a\u00020 2\u0006\u0010$\u001a\u00020%H\u0002J\u0010\u0010&\u001a\u00020 2\u0006\u0010\'\u001a\u00020(H\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u00020\u00048BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0006\u0010\u0007R\u001e\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR\u001e\u0010\u000e\u001a\u00020\u000f8\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013R\u0016\u0010\u0014\u001a\n \u0016*\u0004\u0018\u00010\u00150\u0015X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006)"}, d2 = {"Lcom/example/roombooking/presentation/events/EventsListFragment;", "Landroidx/fragment/app/Fragment;", "()V", "_binding", "Lcom/example/roombooking/databinding/FragmentEventsListBinding;", "binding", "getBinding", "()Lcom/example/roombooking/databinding/FragmentEventsListBinding;", "eventRepository", "Lcom/example/roombooking/data/repository/EventRepository;", "getEventRepository", "()Lcom/example/roombooking/data/repository/EventRepository;", "setEventRepository", "(Lcom/example/roombooking/data/repository/EventRepository;)V", "filterHolder", "Lcom/example/roombooking/presentation/events/EventFilterHolder;", "getFilterHolder", "()Lcom/example/roombooking/presentation/events/EventFilterHolder;", "setFilterHolder", "(Lcom/example/roombooking/presentation/events/EventFilterHolder;)V", "shownFmt", "Ljava/time/format/DateTimeFormatter;", "kotlin.jvm.PlatformType", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "onDestroyView", "", "onViewCreated", "view", "openDetail", "event", "Lcom/example/roombooking/domain/model/Event;", "showSummary", "f", "Lcom/example/roombooking/presentation/events/EventFilter;", "app_debug"})
public final class EventsListFragment extends androidx.fragment.app.Fragment {
    @org.jetbrains.annotations.Nullable()
    private com.example.roombooking.databinding.FragmentEventsListBinding _binding;
    @javax.inject.Inject()
    public com.example.roombooking.data.repository.EventRepository eventRepository;
    @javax.inject.Inject()
    public com.example.roombooking.presentation.events.EventFilterHolder filterHolder;
    private final java.time.format.DateTimeFormatter shownFmt = null;
    
    public EventsListFragment() {
        super();
    }
    
    private final com.example.roombooking.databinding.FragmentEventsListBinding getBinding() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.example.roombooking.data.repository.EventRepository getEventRepository() {
        return null;
    }
    
    public final void setEventRepository(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.EventRepository p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.example.roombooking.presentation.events.EventFilterHolder getFilterHolder() {
        return null;
    }
    
    public final void setFilterHolder(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.presentation.events.EventFilterHolder p0) {
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public android.view.View onCreateView(@org.jetbrains.annotations.NotNull()
    android.view.LayoutInflater inflater, @org.jetbrains.annotations.Nullable()
    android.view.ViewGroup container, @org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
        return null;
    }
    
    @java.lang.Override()
    public void onViewCreated(@org.jetbrains.annotations.NotNull()
    android.view.View view, @org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void showSummary(com.example.roombooking.presentation.events.EventFilter f) {
    }
    
    private final void openDetail(com.example.roombooking.domain.model.Event event) {
    }
    
    @java.lang.Override()
    public void onDestroyView() {
    }
}