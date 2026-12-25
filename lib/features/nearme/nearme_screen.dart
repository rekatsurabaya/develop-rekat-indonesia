import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';
import '../../core/data/lapor_repository.dart';
import '../../core/state/app_controller.dart';
import '../../core/theme/app_theme.dart';
import '../../core/widgets/lapor_shell.dart';

class NearmeScreen extends StatefulWidget {
  final AppController controller;

  const NearmeScreen({super.key, required this.controller});

  @override
  State<NearmeScreen> createState() => _NearmeScreenState();
}

class _NearmeScreenState extends State<NearmeScreen> {
  final MapController _mapController = MapController();
  List<String> _regions = [];
  String? _selectedRegion;
  List<FacilityItem> _facilities = [];
  FacilityItem? _selectedFacility;
  String _searchQuery = '';
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _initData();
  }

  Future<void> _initData() async {
    final regions = await widget.controller.repo.fetchRegions();
    final facilities = await widget.controller.repo.fetchFacilities();
    if (mounted) {
      setState(() {
        _regions = regions..sort();
        _facilities = facilities;
        _loading = false;
      });
    }
  }

  Future<void> _onRegionChanged(String? region) async {
    setState(() {
      _selectedRegion = region;
      _selectedFacility = null;
      _loading = true;
    });
    final facilities = await widget.controller.repo.fetchFacilities(region: region);
    if (mounted) {
      setState(() {
        _facilities = facilities;
        _loading = false;
      });
      final firstPoint = _parseLatLng(facilities.firstOrNull);
      if (firstPoint != null) {
        _mapController.move(firstPoint, 11.5);
      }
    }
  }

  LatLng? _parseLatLng(FacilityItem? item) {
    if (item == null) return null;
    final lat = double.tryParse(item.latitude);
    final lng = double.tryParse(item.longitude);
    if (lat == null || lng == null || lat.abs() > 90 || lng.abs() > 180) {
      return null;
    }
    return LatLng(lat, lng);
  }

  List<FacilityItem> get _filteredFacilities {
    if (_searchQuery.trim().isEmpty) return _facilities;
    final q = _searchQuery.toLowerCase();
    return _facilities
        .where(
          (f) =>
              f.name.toLowerCase().contains(q) ||
              f.district.toLowerCase().contains(q) ||
              f.region.toLowerCase().contains(q),
        )
        .toList();
  }

  Future<void> _openMaps(FacilityItem item) async {
    final uri = Uri.parse(
      'https://www.google.com/maps/search/?api=1&query=${item.latitude},${item.longitude}',
    );
    await launchUrl(uri, mode: LaunchMode.externalApplication);
  }

  void _openFilterDialog() {
    showModalBottomSheet(
      context: context,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(18)),
      ),
      builder: (ctx) => Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          const Padding(
            padding: EdgeInsets.all(16),
            child: Text(
              'Filter Provinsi Faskes',
              style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
            ),
          ),
          SizedBox(
            height: 320,
            child: ListView(
              children: [
                ListTile(
                  title: const Text('Semua Provinsi (553 Faskes)'),
                  trailing: _selectedRegion == null
                      ? const Icon(Icons.check, color: AppColors.coralRed)
                      : null,
                  onTap: () {
                    Navigator.pop(ctx);
                    _onRegionChanged(null);
                  },
                ),
                ..._regions.map(
                  (r) => ListTile(
                    title: Text(r),
                    trailing: _selectedRegion == r
                        ? const Icon(Icons.check, color: AppColors.coralRed)
                        : null,
                    onTap: () {
                      Navigator.pop(ctx);
                      _onRegionChanged(r);
                    },
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final visible = _filteredFacilities;
    final markers = <Marker>[];
    for (final f in visible) {
      final pos = _parseLatLng(f);
      if (pos == null) continue;
      markers.add(
        Marker(
          point: pos,
          width: 38,
          height: 38,
          child: GestureDetector(
            onTap: () => setState(() => _selectedFacility = f),
            child: Container(
              decoration: BoxDecoration(
                color: _selectedFacility?.id == f.id
                    ? AppColors.coralRed
                    : const Color(0xFF1976D2),
                shape: BoxShape.circle,
                border: Border.all(color: AppColors.white, width: 2),
                boxShadow: [
                  BoxShadow(
                    color: Colors.black.withValues(alpha: 0.2),
                    blurRadius: 4,
                  ),
                ],
              ),
              child: const Icon(
                Icons.local_hospital,
                color: AppColors.white,
                size: 18,
              ),
            ),
          ),
        ),
      );
    }

    return LaporInnerScaffold(
      controller: widget.controller,
      title: widget.controller.tr('Get Access', 'Dapatkan Akses'),
      body: Stack(
        children: [
          FlutterMap(
            mapController: _mapController,
            options: const MapOptions(
              initialCenter: LatLng(-7.2575, 112.7521), // Surabaya / Indonesia default
              initialZoom: 11.5,
            ),
            children: [
              TileLayer(
                urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                userAgentPackageName: 'org.rekat4indonesia.lapor_tbc_flutter',
              ),
              MarkerLayer(markers: markers),
            ],
          ),
          // Floating Search Bar & Hospitals Chip (matching 12_dapatkan_akses.png)
          Positioned(
            top: 12,
            left: 16,
            right: 16,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Material(
                  elevation: 3,
                  borderRadius: BorderRadius.circular(24),
                  color: AppColors.white,
                  child: TextField(
                    decoration: const InputDecoration(
                      hintText: 'Search anything here',
                      border: InputBorder.none,
                      enabledBorder: InputBorder.none,
                      focusedBorder: InputBorder.none,
                      fillColor: Colors.transparent,
                      suffixIcon: Icon(Icons.search, color: AppColors.textMuted),
                    ),
                    onChanged: (v) => setState(() => _searchQuery = v),
                  ),
                ),
                const SizedBox(height: 10),
                GestureDetector(
                  onTap: _openFilterDialog,
                  child: Container(
                    padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 6),
                    decoration: BoxDecoration(
                      color: AppColors.white,
                      borderRadius: BorderRadius.circular(18),
                      boxShadow: [
                        BoxShadow(
                          color: Colors.black.withValues(alpha: 0.12),
                          blurRadius: 4,
                        ),
                      ],
                    ),
                    child: Text(
                      _selectedRegion ?? 'Hospitals',
                      style: const TextStyle(
                        color: AppColors.textDark,
                        fontSize: 13,
                        fontWeight: FontWeight.w500,
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
          // Selected Marker Popup Card (matching 13_terhubung map card)
          if (_selectedFacility != null)
            Positioned(
              left: 24,
              right: 24,
              bottom: 110,
              child: Card(
                color: AppColors.white,
                child: ListTile(
                  title: Text(
                    _selectedFacility!.name,
                    style: const TextStyle(
                      fontWeight: FontWeight.bold,
                      color: AppColors.textDark,
                    ),
                  ),
                  subtitle: Text(
                    '${_selectedFacility!.district}, ${_selectedFacility!.region}',
                    style: const TextStyle(color: AppColors.textMuted),
                  ),
                  trailing: IconButton(
                    icon: const Icon(Icons.open_in_new, color: AppColors.toscaGreen),
                    onPressed: () => _openMaps(_selectedFacility!),
                  ),
                ),
              ),
            ),
          // Red Filter Gear Button (bottom right, matching 12_dapatkan_akses.png)
          Positioned(
            right: 16,
            bottom: 84,
            child: Material(
              color: AppColors.coralRed,
              borderRadius: BorderRadius.circular(8),
              elevation: 3,
              child: InkWell(
                onTap: _openFilterDialog,
                borderRadius: BorderRadius.circular(8),
                child: const Padding(
                  padding: EdgeInsets.all(9),
                  child: Icon(Icons.settings, color: AppColors.white, size: 22),
                ),
              ),
            ),
          ),
          // Bottom Sheet Handle & Facility List (553 Faskes)
          DraggableScrollableSheet(
            initialChildSize: 0.3,
            minChildSize: 0.045,
            maxChildSize: 0.65,
            builder: (_, scrollCtrl) => Container(
              decoration: const BoxDecoration(
                borderRadius: BorderRadius.vertical(top: Radius.circular(18)),
                boxShadow: [
                  BoxShadow(color: Colors.black12, blurRadius: 10),
                ],
              ),
              child: Material(
                color: AppColors.white,
                borderRadius: const BorderRadius.vertical(top: Radius.circular(18)),
                elevation: 4,
                child: CustomScrollView(
                controller: scrollCtrl,
                slivers: [
                  SliverToBoxAdapter(
                    child: Column(
                      children: [
                        const SizedBox(height: 10),
                        Container(
                          width: 44,
                          height: 4,
                          decoration: BoxDecoration(
                            color: AppColors.borderLight,
                            borderRadius: BorderRadius.circular(2),
                          ),
                        ),
                        const SizedBox(height: 10),
                        Padding(
                          padding: const EdgeInsets.only(bottom: 6),
                          child: Text(
                            _loading
                                ? 'Memuat faskes...'
                                : '${visible.length} Fasilitas Kesehatan TBC',
                            style: const TextStyle(
                              fontSize: 12,
                              fontWeight: FontWeight.w600,
                              color: AppColors.textMuted,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                  SliverList(
                    delegate: SliverChildBuilderDelegate(
                      (_, idx) {
                        final f = visible[idx];
                        return ListTile(
                          leading: const CircleAvatar(
                            backgroundColor: AppColors.coralRed,
                            child: Icon(Icons.local_hospital,
                                color: AppColors.white, size: 18),
                          ),
                          title: Text(f.name,
                              style: const TextStyle(color: AppColors.textDark)),
                          subtitle: Text(
                            '${f.district}, ${f.region}',
                            style: const TextStyle(color: AppColors.textMuted),
                          ),
                          trailing: IconButton(
                            icon: const Icon(Icons.directions,
                                color: AppColors.toscaGreen),
                            onPressed: () => _openMaps(f),
                          ),
                          onTap: () {
                            setState(() => _selectedFacility = f);
                            final p = _parseLatLng(f);
                            if (p != null) _mapController.move(p, 14);
                          },
                        );
                      },
                      childCount: visible.length,
                    ),
                  ),
                ],
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}
