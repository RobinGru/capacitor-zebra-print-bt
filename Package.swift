// swift-tools-version: 6.0
import PackageDescription

let package = Package(
    name: "CapacitorZebraPrintBt",
    platforms: [.iOS(.v16)],
    products: [.library(name: "CapacitorZebraPrintBt", targets: ["CapacitorZebraPrintBt"])],
    dependencies: [.package(url: "https://github.com/ionic-team/capacitor.git", from: "9.0.0")],
    targets: [
        .target(
            name: "CapacitorZebraPrintBt",
            dependencies: [.product(name: "Capacitor", package: "capacitor")],
            path: "ios/Plugin",
            exclude: ["Info.plist", "CapacitorZebraPrinterBTPlugin.h"],
            swiftSettings: [.swiftLanguageMode(.v5)]
        )
    ]
)
