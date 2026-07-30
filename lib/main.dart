import 'package:flutter/material.dart';
import 'package:webview_flutter/webview_flutter.dart';
import 'package:google_fonts/google_fonts.dart';

// Import halaman-halaman baru
import 'pages/home_page.dart';
import 'pages/mood_tracker_page.dart';
import 'pages/cloud_control_page.dart';
import 'pages/settings_page.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Gabut App',
      theme: ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(seedColor: const Color(0xFF0077D8)),
        textTheme: GoogleFonts.poppinsTextTheme(),
      ),
      home: const MainNavigation(),
    );
  }
}

class MainNavigation extends StatefulWidget {
  const MainNavigation({super.key});

  @override
  State<MainNavigation> createState() => _MainNavigationState();
}

class _MainNavigationState extends State<MainNavigation> {
  int _selectedIndex = 0;
  late final WebViewController _webController;

  @override
  void initState() {
    super.initState();
    _webController = WebViewController()
      ..setJavaScriptMode(JavaScriptMode.unrestricted)
      ..loadRequest(Uri.parse('https://gabut-app.netlify.app/'));
  }

  @override
  Widget build(BuildContext context) {
    final List<Widget> pages = [
      GabutWebView(controller: _webController),
      const MoodTrackerPage(),
      const CloudChatControlPage(),
      const SettingsPage(),
    ];

    return Scaffold(
      appBar: _selectedIndex == 0 ? null : AppBar(
        title: Text(_getAppBarTitle(), style: const TextStyle(fontWeight: FontWeight.bold, color: Colors.white)),
        centerTitle: true,
        backgroundColor: const Color(0xFF0095FF),
      ),
      body: IndexedStack(index: _selectedIndex, children: pages),
      bottomNavigationBar: BottomNavigationBar(
        currentIndex: _selectedIndex,
        onTap: (index) => setState(() => _selectedIndex = index),
        type: BottomNavigationBarType.fixed,
        selectedItemColor: const Color(0xFF00B4D8),
        items: const [
          BottomNavigationBarItem(icon: Icon(Icons.language_rounded), label: 'Home'),
          BottomNavigationBarItem(icon: Icon(Icons.emoji_emotions_rounded), label: 'Mood'),
          BottomNavigationBarItem(icon: Icon(Icons.cloud_outlined), label: 'Cloud'),
          BottomNavigationBarItem(icon: Icon(Icons.settings_rounded), label: 'Settings'),
        ],
      ),
    );
  }

  String _getAppBarTitle() {
    if (_selectedIndex == 1) return 'Mood Harian';
    if (_selectedIndex == 2) return 'Cloud Control';
    return 'Settings';
  }
}

