FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

# The VC8000 post-processor lets the stateful v4l2videodec (v4l2jpegdec)
# scale and convert on the CAPTURE queue from the downstream caps.
SRC_URI += "file://0001-v4l2videodec-scaling-decoder-sink-caps-without-downstream-size-S_FMT-from-caps.patch"
