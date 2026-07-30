import 'package:flutter/material.dart';

class SettingsPage extends StatelessWidget {
  const SettingsPage({super.key});

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        ListTile(
          leading: const Icon(Icons.info_outline, color: Color(0xFF00B4D8)),
          title: const Text('Gabut App', style: TextStyle(fontWeight: FontWeight.w600)),
          subtitle: const Text('Versi 1.1.0'),
        ),
      ],
    );
  }
}