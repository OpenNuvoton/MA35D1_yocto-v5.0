SUMMARY = "nucanvas GStreamer element (several video streams in one shared NV12 canvas)"
DESCRIPTION = "GStreamer element that places several video streams into one \
shared NV12 canvas. With the patched v4l2jpegdec and v4l2slh264dec the VC8000 \
decoders write their picture straight into their cell of the canvas, so several \
live previews share one display plane."
LICENSE = "CLOSED"

DEPENDS = "gstreamer1.0 gstreamer1.0-plugins-base libdrm"

SRC_URI = "git://github.com/OpenNuvoton/MA35D1_Graphics.git;protocol=https;branch=master"
SRCREV = "98dd867880ba3f3aab8aca1b8be8fe2afd5424a6"
PV = "1.2+git${SRCPV}"
S = "${WORKDIR}/git/gst/nucanvas"

inherit meson pkgconfig

FILES:${PN} += "${libdir}/gstreamer-1.0/libgstnucanvas.so"
FILES:${PN}-dev:remove = "${libdir}/gstreamer-1.0/libgstnucanvas.so"
INSANE_SKIP:${PN} += "dev-so"
