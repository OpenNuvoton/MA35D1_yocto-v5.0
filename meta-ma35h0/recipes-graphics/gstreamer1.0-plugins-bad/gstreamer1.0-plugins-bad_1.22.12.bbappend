FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI+="file://0001-Add-nufbdevsink-plugin-for-MA35H0-VC8000.patch"

# Adds an ivi_surface role to waylandsink (alongside its existing
# xdg_toplevel path) so it can present under ivi-shell as well as
# kiosk-shell. Only applied on Wayland-enabled distros.
SRC_URI += "${@bb.utils.contains('DISTRO_FEATURES', 'wayland', 'file://0002-waylandsink-ivi-application-support.patch', '', d)}"

# V4L2 stateless decoders (v4l2slh264dec) output dmabuf-backed NV12 with plain
# video/x-raw caps. Let waylandsink accept the dmabuf formats on those caps so
# the decoder output is imported zero-copy via zwp_linux_dmabuf_v1.
SRC_URI += "file://0003-waylandsink-accept-dmabuf-formats-on-system-memory-caps.patch"

# The VC8000 post-processor lets the stateless V4L2 decoders (v4l2codecs) scale
# in hardware: the negotiated size follows downstream (0004), the RGB CAPTURE
# formats are mapped (0005) and h264dec gets an "add-borders" letterbox
# property (0006).
SRC_URI += "file://0004-v4l2codecs-scaling-decoder-stepwise-sizes-S_FMT-from.patch \
            file://0005-v4l2codecs-map-XBGR32-BGRx-and-RGB565-RGB16-for-PP-R.patch \
            file://0006-v4l2codecs-h264dec-add-borders-property-letterbox-vi.patch"

# Canvas mode of h264dec: composes the picture into a cell of a shared canvas
# when downstream (the nucanvas element) answers the "nucanvas/cell" query.
SRC_URI += "file://0007-v4l2codecs-h264dec-canvas-mode-compose-into-a-cell-of-a-shared-canvas.patch"
