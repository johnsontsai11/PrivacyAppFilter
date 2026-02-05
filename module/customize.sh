#!/system/bin/sh
# KernelSU Module Installation Script

MODPATH=${0%/*}

# Set permissions
set_perm_recursive $MODPATH 0 0 0755 0644
set_perm_recursive $MODPATH/webroot 0 0 0755 0644

ui_print "- Installing Privacy App Filter"
ui_print "- WebUI will be available in KernelSU Manager"
