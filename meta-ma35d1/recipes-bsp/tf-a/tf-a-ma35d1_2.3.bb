SUMMARY = "Trusted Firmware-A for MA35D1"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://license.rst;md5=1dd070c98a281d18d9eefd938729b031"

FILESEXTRAPATHS:prepend_ma35d1 := "${THISDIR}/tf-a-ma35d1:"

SRC_URI = "git://github.com/OpenNuvoton/MA35D1_arm-trusted-firmware-v2.3.git;branch=master;protocol=https"
SRC_URI += "file://${TFA_DDR_HEADER}"
# NOTE: 0001-Add-no-warn-rwx-segments.patch removed (2026-08-02).
# The --no-warn-rwx-segments linker fix it applied is now merged directly
# into the upstream master branch (as part of make_helpers/build_macros.mk),
# with an improved version that auto-detects linker support instead of
# unconditionally passing the flag. Re-applying this patch on top of the
# updated upstream source now fails ("Hunk #1 FAILED at 473") because the
# target lines it expects to modify no longer exist in their original form.

SECTION = "bootloaders"
SRCREV = "${TFA_SRCREV}"
PV = "${TF_VERSION}+git${SRCPV}"
TF_VERSION = "2.3"
S = "${WORKDIR}/git"

PACKAGE_ARCH = "${MACHINE_ARCH}"
FILESEXTRAPATHS:prepend := "${THISDIR}/tf-a-ma35d1:"

inherit deploy

PROVIDES += "virtual/trusted-firmware-a"
DEPENDS += "dtc-native"
COMPATIBLE_MACHINE = "(ma35d1)"

# Let the Makefile handle setting up the CFLAGS and LDFLAGS as it is
# a standalone application
LDFLAGS[unexport] = "1"
CFLAGS[unexport] = "1"
LD[unexport] = "1"
AS[unexport] = "1"


# Configure ma35d1 make settings
PLATFORM = "${TFA_PLATFORM}"
export CROSS_COMPILE="${TARGET_PREFIX}"
export ARCH="arm64"

do_compile:prepend() {
    if echo ${TFA_DTB} | grep -q "custom"; then
        cp ${WORKDIR}/${TFA_DDR_HEADER} ${S}/plat/nuvoton/ma35d1/include/custom_ddr.h
    fi
}

do_deploy() {
    install -Dm 0644 ${S}/build/${PLATFORM}/release/bl2.bin ${DEPLOYDIR}/${BOOT_TOOLS}/bl2-${PLATFORM}.bin
    install -Dm 0644 ${S}/build/${PLATFORM}/release/fdts/${TFA_DTB}.dtb ${DEPLOYDIR}/${BOOT_TOOLS}/bl2-${PLATFORM}.dtb
    install -Dm 0644 ${S}/build/${PLATFORM}/release/bl31.bin ${DEPLOYDIR}/${BOOT_TOOLS}/bl31-${PLATFORM}.bin
    install -Dm 0755 ${S}/tools/fiptool/fiptool  ${DEPLOYDIR}/${BOOT_TOOLS}/fiptool
}

do_compile() {

    TFA_OPT=" NEED_BL31=yes NEED_BL33=yes MA35D1_PMIC=${TFA_PMIC} MA35D1_CPU_CORE=${TFA_CPU_VOLTAGE}"
    if [ "${SECURE_BOOT}" = "yes" ]; then
        TFA_OPT="${TFA_OPT} FIP_DE_AES=1"
    fi
    if [ "${MA35_ANTI_ROLLBACK_AB_BOOT}" = "1" ]; then
        TFA_OPT="${TFA_OPT} OTP_ANTI_ROLLBACK=1 MA35_ANTI_ROLLBACK_AB_BOOT=1 MA35_BL2_VERSION=${MA35_ARB_BL2_VER} MA35_BL31_VERSION=${MA35_ARB_BL31_VER}"
    fi
    if [ "${MA35_SYSTEM_RESET_WDT1}" = "1" ]; then
        TFA_OPT="${TFA_OPT} MA35_SYSTEM_RESET_WDT1=1"
    fi
    if [ "${TFA_LOAD_SCP}" = "yes" ]; then
        TFA_OPT="${TFA_OPT} NEED_SCP_BL2=yes"
        if [ "${TFA_SCP_M4}" = "no" ]; then
            TFA_OPT="${TFA_OPT} MA35D1_SCPBL2_BASE=${TFA_SCP_BASE}"
        fi
    fi

    if [ "${DDR_AUTO_DETECT}" = "yes" ]; then
        TFA_OPT="${TFA_OPT} DDR_AUTO_DETECT=1"
    fi

    if ${@bb.utils.contains('MACHINE_FEATURES', 'optee', 'true', 'false', d)}; then
        TFA_OPT="${TFA_OPT} NEED_BL32=yes"
        if echo ${TFA_DTB} | grep -q "custom"; then
            DSIZE=$(expr $(printf "%d\n" ${TFA_DDR_SIZE}) \- $(printf "%d\n" 0x800000))
            SBASE=$(expr $(printf "%d\n" ${TFA_DDR_SIZE}) \+ $(printf "%d\n" 0x7F800000))
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=${DSIZE} \
                MA35D1_DDR_MAX_SIZE=${TFA_DDR_SIZE} \
                MA35D1_DRAM_S_BASE=${SBASE} \
                MA35D1_BL32_BASE=${SBASE} -C ${S} realclean
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=${DSIZE} \
                MA35D1_DDR_MAX_SIZE=${TFA_DDR_SIZE} \
                MA35D1_DRAM_S_BASE=${SBASE} \
                MA35D1_BL32_BASE=${SBASE} -C ${S} all
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=${DSIZE} \
                MA35D1_DDR_MAX_SIZE=${TFA_DDR_SIZE} \
                MA35D1_DRAM_S_BASE=${SBASE} \
                MA35D1_BL32_BASE=${SBASE} -C ${S} fiptool
	elif echo ${TFA_DTB} | grep -q "128"; then
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=0x07800000 \
                MA35D1_DDR_MAX_SIZE=0x8000000 \
                MA35D1_DRAM_S_BASE=0x87800000 \
                MA35D1_BL32_BASE=0x87800000 -C ${S} realclean
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=0x07800000 \
                MA35D1_DDR_MAX_SIZE=0x8000000 \
                MA35D1_DRAM_S_BASE=0x87800000 \
                MA35D1_BL32_BASE=0x87800000 -C ${S} all
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=0x07800000 \
                MA35D1_DDR_MAX_SIZE=0x8000000 \
                MA35D1_DRAM_S_BASE=0x87800000 \
                MA35D1_BL32_BASE=0x87800000-C ${S} fiptool
        elif echo ${TFA_DTB} | grep -q "256"; then
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} -C ${S} realclean
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} -C ${S} all
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} -C ${S} fiptool
        elif echo ${TFA_DTB} | grep -q "1g"; then
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=0x3F800000 \
                MA35D1_DDR_MAX_SIZE=0x40000000 \
                MA35D1_DRAM_S_BASE=0xBF800000 \
                MA35D1_BL32_BASE=0xBF800000 -C ${S} realclean
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=0x3F800000 \
                MA35D1_DDR_MAX_SIZE=0x40000000 \
                MA35D1_DRAM_S_BASE=0xBF800000 \
                MA35D1_BL32_BASE=0xBF800000 -C ${S} all
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=0x3F800000 \
                MA35D1_DDR_MAX_SIZE=0x40000000 \
                MA35D1_DRAM_S_BASE=0xBF800000 \
                MA35D1_BL32_BASE=0xBF800000-C ${S} fiptool
	elif echo ${TFA_DTB} | grep -q "512"; then
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=0x1F800000 \
                MA35D1_DDR_MAX_SIZE=0x20000000 \
                MA35D1_DRAM_S_BASE=0x9F800000 \
                MA35D1_BL32_BASE=0x9F800000 -C ${S} realclean
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=0x1F800000 \
                MA35D1_DDR_MAX_SIZE=0x20000000 \
                MA35D1_DRAM_S_BASE=0x9F800000 \
                MA35D1_BL32_BASE=0x9F800000 -C ${S} all
            oe_runmake PLAT=${PLATFORM} ${TFA_OPT} \
                MA35D1_DRAM_SIZE=0x1F800000 \
                MA35D1_DDR_MAX_SIZE=0x20000000 \
                MA35D1_DRAM_S_BASE=0x9F800000 \
                MA35D1_BL32_BASE=0x9F800000-C ${S} fiptool	
	fi
    else
       oe_runmake PLAT=${PLATFORM} ${TFA_OPT} -C ${S} realclean
       oe_runmake PLAT=${PLATFORM} ${TFA_OPT} -C ${S} all
       oe_runmake PLAT=${PLATFORM} ${TFA_OPT} -C ${S} fiptool
    fi
}
addtask deploy after do_compile
