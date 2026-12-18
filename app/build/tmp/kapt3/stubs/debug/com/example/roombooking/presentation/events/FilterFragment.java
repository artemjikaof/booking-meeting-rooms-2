package com.example.roombooking.presentation.events;

@dagger.hilt.android.AndroidEntryPoint()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000p\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u001d\u001a\u00020\u001eH\u0002J\u0017\u0010\u001f\u001a\u00020\u001e2\b\u0010 \u001a\u0004\u0018\u00010!H\u0002\u00a2\u0006\u0002\u0010\"J$\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\b\u0010\'\u001a\u0004\u0018\u00010(2\b\u0010)\u001a\u0004\u0018\u00010*H\u0016J\b\u0010+\u001a\u00020\u001eH\u0016J\u001a\u0010,\u001a\u00020\u001e2\u0006\u0010-\u001a\u00020$2\b\u0010)\u001a\u0004\u0018\u00010*H\u0016J&\u0010.\u001a\u00020\u001e2\b\u0010/\u001a\u0004\u0018\u00010\t2\u0012\u00100\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u001e01H\u0002J\b\u00102\u001a\u00020\u001eH\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u00020\u00048BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0006\u0010\u0007R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\tX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001e\u0010\u000b\u001a\u00020\f8\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u001e\u0010\u0011\u001a\u00020\u00128\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u0014\"\u0004\b\u0015\u0010\u0016R\u0014\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00190\u0018X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u001a\u001a\n \u001c*\u0004\u0018\u00010\u001b0\u001bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u00063"}, d2 = {"Lcom/example/roombooking/presentation/events/FilterFragment;", "Landroidx/fragment/app/Fragment;", "()V", "_binding", "Lcom/example/roombooking/databinding/FragmentFilterBinding;", "binding", "getBinding", "()Lcom/example/roombooking/databinding/FragmentFilterBinding;", "dateFrom", "Ljava/time/LocalDate;", "dateTo", "filterHolder", "Lcom/example/roombooking/presentation/events/EventFilterHolder;", "getFilterHolder", "()Lcom/example/roombooking/presentation/events/EventFilterHolder;", "setFilterHolder", "(Lcom/example/roombooking/presentation/events/EventFilterHolder;)V", "roomRepository", "Lcom/example/roombooking/data/repository/RoomRepository;", "getRoomRepository", "()Lcom/example/roombooking/data/repository/RoomRepository;", "setRoomRepository", "(Lcom/example/roombooking/data/repository/RoomRepository;)V", "rooms", "", "Lcom/example/roombooking/domain/model/Room;", "shownFmt", "Ljava/time/format/DateTimeFormatter;", "kotlin.jvm.PlatformType", "applyFilter", "", "loadRooms", "selectedRoomId", "", "(Ljava/lang/Long;)V", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "onDestroyView", "onViewCreated", "view", "pickDate", "initial", "onPicked", "Lkotlin/Function1;", "showDates", "app_debug"})
public final class FilterFragment extends androidx.fragment.app.Fragment {
    @org.jetbrains.annotations.Nullable()
    private com.example.roombooking.databinding.FragmentFilterBinding _binding;
    @javax.inject.Inject()
    public com.example.roombooking.presentation.events.EventFilterHolder filterHolder;
    @javax.inject.Inject()
    public com.example.roombooking.data.repository.RoomRepository roomRepository;
    @org.jetbrains.annotations.NotNull()
    private java.util.List<com.example.roombooking.domain.model.Room> rooms;
    @org.jetbrains.annotations.Nullable()
    private java.time.LocalDate dateFrom;
    @org.jetbrains.annotations.Nullable()
    private java.time.LocalDate dateTo;
    private final java.time.format.DateTimeFormatter shownFmt = null;
    
    public FilterFragment() {
        super();
    }
    
    private final com.example.roombooking.databinding.FragmentFilterBinding getBinding() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.example.roombooking.presentation.events.EventFilterHolder getFilterHolder() {
        return null;
    }
    
    public final void setFilterHolder(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.presentation.events.EventFilterHolder p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.example.roombooking.data.repository.RoomRepository getRoomRepository() {
        return null;
    }
    
    public final void setRoomRepository(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.RoomRepository p0) {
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
    
    private final void loadRooms(java.lang.Long selectedRoomId) {
    }
    
    private final void applyFilter() {
    }
    
    private final void showDates() {
    }
    
    private final void pickDate(java.time.LocalDate initial, kotlin.jvm.functions.Function1<? super java.time.LocalDate, kotlin.Unit> onPicked) {
    }
    
    @java.lang.Override()
    public void onDestroyView() {
    }
}