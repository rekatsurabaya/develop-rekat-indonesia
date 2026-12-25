import 'package:material_ui/material_ui.dart';
import '../config/env_config.dart';
import '../data/lapor_repository.dart';
import '../data/seed_loader.dart';
import '../network/api_client.dart';

enum AppRoute {
  home,
  rights,
  info,
  access,
  connected,
  report,
  survey,
  notifications,
  settings,
  login,
  profile,
  terms,
}

class AppController extends ChangeNotifier {
  final LaporRepository repo;
  final List<AppRoute> _history = [AppRoute.home];

  Map<String, String> labels = {};
  Map<String, String>? session;
  bool isDarkMode = false;
  int languageId = 43; // 43 = Bahasa Indonesia, 1 = English
  bool isTourOpen = false;
  int tourStep = 0;
  bool ready = false;

  AppController({EnvConfig config = EnvConfig.staging, LaporRepository? repo})
      : repo = repo ?? LaporRepository(api: ApiClient(config: config));

  AppRoute get currentRoute => _history.last;

  Future<void> bootstrap() async {
    labels = await SeedLoader.loadTranslations();
    session = await repo.getSession();
    ready = true;
    notifyListeners();
    // Fire-and-forget: re-send reports that failed earlier; never block startup.
    repo.retryPendingReports().catchError((Object _) {});
  }

  void navigateTo(AppRoute route) {
    if (route == AppRoute.home) {
      _history
        ..clear()
        ..add(AppRoute.home);
    } else if (_history.last != route) {
      _history.add(route);
    }
    notifyListeners();
  }

  void goBack() {
    if (_history.length > 1) {
      _history.removeLast();
    } else {
      _history
        ..clear()
        ..add(AppRoute.home);
    }
    notifyListeners();
  }

  void startTour() {
    isTourOpen = true;
    tourStep = 0;
    notifyListeners();
  }

  void nextTourStep() {
    if (tourStep < 5) {
      tourStep++;
    } else {
      isTourOpen = false;
      tourStep = 0;
    }
    notifyListeners();
  }

  void prevTourStep() {
    if (tourStep > 0) {
      tourStep--;
      notifyListeners();
    }
  }

  void closeTour() {
    isTourOpen = false;
    tourStep = 0;
    notifyListeners();
  }

  void toggleTheme([bool? dark]) {
    isDarkMode = dark ?? !isDarkMode;
    notifyListeners();
  }

  void setLanguage(int langId) {
    languageId = langId;
    notifyListeners();
  }

  Future<void> refreshSession() async {
    session = await repo.getSession();
    notifyListeners();
  }

  Future<void> logout() async {
    await repo.clearSession();
    session = null;
    notifyListeners();
  }

  String tr(String key, String fallback) {
    if (languageId == 1) return key;
    return labels[key] ?? fallback;
  }
}
