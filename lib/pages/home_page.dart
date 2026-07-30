import 'package:flutter/material.dart';
import 'package:webview_flutter/webview_flutter.dart';

class GabutWebView extends StatelessWidget {
  final WebViewController controller;
  const GabutWebView({super.key, required this.controller});

  @override
  Widget build(BuildContext context) {
    return PopScope(
      canPop: false,
      onPopInvokedWithResult: (didPop, result) async {
        if (didPop) return;
        if (await controller.canGoBack()) {
          await controller.goBack();
        }
      },
      child: SafeArea(
        top: false,
        child: WebViewWidget(controller: controller),
      ),
    );
  }
}