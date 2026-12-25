import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';
import 'core/config/env_config.dart';
import 'core/state/app_controller.dart';
import 'core/theme/app_theme.dart';
import 'features/auth/login_screen.dart';
import 'features/forum/forum_screen.dart';
import 'features/home/home_screen.dart';
import 'features/information/information_screen.dart';
import 'features/nearme/nearme_screen.dart';
import 'features/notifications/notifications_screen.dart';
import 'features/profile/profile_screen.dart';
import 'features/report/report_screen.dart';
import 'features/rights/rights_screen.dart';
import 'features/survey/survey_screen.dart';

/// Pilih environment saat build: `--dart-define=APP_ENV=production`
/// (wajib disertai `--dart-define=AES_PASSPHRASE=...`). Default: staging.
const String _appEnv = String.fromEnvironment('APP_ENV', defaultValue: 'staging');

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  SystemChrome.setPreferredOrientations([DeviceOrientation.portraitUp]);
  final config = _appEnv == 'production'
      ? EnvConfig.productionChecked
      : EnvConfig.staging;
  runApp(LaporTbcApp(config: config));
}

class LaporTbcApp extends StatefulWidget {
  final EnvConfig config;

  const LaporTbcApp({super.key, required this.config});

  @override
  State<LaporTbcApp> createState() => _LaporTbcAppState();
}

class _LaporTbcAppState extends State<LaporTbcApp> {
  late final AppController _controller;

  @override
  void initState() {
    super.initState();
    _controller = AppController(config: widget.config)..bootstrap();
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  Widget _buildActiveScreen() {
    if (!_controller.ready) {
      return const Scaffold(
        body: Center(child: CircularProgressIndicator()),
      );
    }

    switch (_controller.currentRoute) {
      case AppRoute.home:
        return HomeScreen(controller: _controller);
      case AppRoute.rights:
        return RightsScreen(controller: _controller);
      case AppRoute.info:
        return InformationScreen(controller: _controller);
      case AppRoute.access:
        return NearmeScreen(controller: _controller);
      case AppRoute.connected:
        return ForumScreen(controller: _controller);
      case AppRoute.report:
        return ReportScreen(controller: _controller);
      case AppRoute.survey:
        return SurveyScreen(controller: _controller);
      case AppRoute.notifications:
        return NotificationsScreen(controller: _controller);
      case AppRoute.settings:
      case AppRoute.terms:
        return SettingsScreen(controller: _controller);
      case AppRoute.login:
        return LoginScreen(controller: _controller);
      case AppRoute.profile:
        return ProfileScreen(controller: _controller);
    }
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _controller,
      builder: (context, _) => MaterialApp(
        title: 'rekatindonesia',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.lightTheme(),
        darkTheme: AppTheme.darkTheme(),
        themeMode: _controller.isDarkMode ? ThemeMode.dark : ThemeMode.light,
        home: PopScope(
          canPop: _controller.currentRoute == AppRoute.home && !_controller.isTourOpen,
          onPopInvokedWithResult: (didPop, _) {
            if (didPop) return;
            if (_controller.isTourOpen) {
              _controller.closeTour();
            } else {
              _controller.goBack();
            }
          },
          child: _buildActiveScreen(),
        ),
      ),
    );
  }
}
