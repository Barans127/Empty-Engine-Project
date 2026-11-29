# Changelog

All notable changes to this project will be documented in this file.

## [Unreleased v2]

### Changes
- Moved `com.engine.root` package to `com.engine.core.root`.

#### Changes to `TopPainter` system
- Interface `MainDraw` renamed to `EndOfFrameTask` for better clarity what it actually does. Usually it is used for updates rather than drawing.
- Renamed `TopPainter` to `EndOfFrameQueue`.
- 

#### Changes to debug shape drawing system
- Moved `ShapeRenderer` feature functions out from `GdxWrapper` to new class: `DebugShapeRenderer`. Now if you need to draw shapes you will need to initialize the new class and draw shapes using it.
- Moved `CustomShapeRenderer` to `com.engine.core.shaperenderer`. Removed all engine related stuff and made clean `ShapeRenderer` copy with only `arc()` method changed.

#### Changes to input system
- Input classes moved to `com.engine.core.inputs`.
- Moved all inputs out from `EndOfFrameQueue`.
