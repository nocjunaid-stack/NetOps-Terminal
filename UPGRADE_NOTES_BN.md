# NetOps Terminal Offline Edition — বাংলা নোট

## এখন যা আছে
- Gmail / Firebase / Google Drive ছাড়াই অ্যাপ চালানো যায়।
- ডিভাইস লিস্ট, নাম, IP, Port, Username, Type এবং Group/POP ফোনে লোকালি সেভ হয়।
- Router, Switch, OLT, Server, POP ও Other ক্যাটাগরি আছে।
- Check বাটনে TCP management-port reachability এবং connection latency দেখা যায়।
- SSH ও Telnet terminal session এবং একাধিক session tab আছে।
- Password inventory-তে সেভ হয় না; Connect করার সময় দিতে হয়।

## এখনো যা পূর্ণাঙ্গ NOC feature নয়
- SNMP v1/v2c/v3 polling ও interface traffic graph
- MikroTik RouterOS API telemetry
- ICMP ping (Android network-এ ICMP block হতে পারে)
- Alert rules, notification engine, uptime history ও report export
- Background/24x7 monitoring server
- SSH known-hosts enrollment UI, SSH key import, SFTP এবং পূর্ণ xterm emulator

## গুরুত্বপূর্ণ
অ্যাপটি ফোনে লোকাল ডেটা রাখে। ফোন বদলালে বা অ্যাপ uninstall করলে inventory স্বয়ংক্রিয়ভাবে অন্য ফোনে যাবে না। Cloud sync ইচ্ছাকৃতভাবে এই Offline Edition থেকে বাদ রাখা হয়েছে।
