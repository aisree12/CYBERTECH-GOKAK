-- Initial non-fabricated seed data for CYBERTECH - GOKAK

INSERT OR IGNORE INTO admin_roles (id, role_name, permissions_json) VALUES
  ('role_owner', 'OWNER', '["ALL"]'),
  ('role_technician', 'TECHNICIAN', '["TICKETS_READ","TICKETS_UPDATE","QUOTES_CREATE"]'),
  ('role_sales', 'SALES', '["PRODUCTS_MANAGE","ENQUIRIES_READ"]');

INSERT OR IGNORE INTO app_settings (setting_key, setting_value) VALUES
  ('business_name', 'CYBERTECH – GOKAK'),
  ('phone_number', '+919342149369'),
  ('whatsapp_number', '+919342149369'),
  ('email', ''),
  ('address_en', 'Gokak, Belagavi District, Karnataka - 591307'),
  ('address_kn', 'ಗೋಕಾಕ, ಬೆಳಗಾವಿ ಜಿಲ್ಲೆ, ಕರ್ನಾಟಕ - 591307'),
  ('working_hours', 'Mon–Sat: 9:30 AM – 8:30 PM');

INSERT OR IGNORE INTO product_categories (id, name_en, name_kn, sort_order) VALUES
  ('desktop', 'Desktop PCs', 'ಡೆಸ್ಕ್‌ಟಾಪ್', 1),
  ('laptop', 'Laptops', 'ಲ್ಯಾಪ್‌ಟಾಪ್', 2),
  ('components', 'Components', 'ಭಾಗಗಳು', 3),
  ('monitors', 'Monitors', 'ಮಾನಿಟರ್', 4),
  ('peripherals', 'Keyboards & Mice', 'ಕೀಬೋರ್ಡ್ ಮತ್ತು ಮೌಸ್', 5),
  ('printers', 'Printers', 'ಪ್ರಿಂಟರ್', 6),
  ('storage', 'Storage & SSD', 'ಸ್ಟೋರೇಜ್ ಮತ್ತು SSD', 7),
  ('ram', 'RAM Upgrades', 'RAM ಅಪ್‌ಗ್ರೇಡ್', 8),
  ('gpu', 'Graphics Cards', 'ಗ್ರಾಫಿಕ್ಸ್ ಕಾರ್ಡ್', 9),
  ('networking', 'Networking & Wi-Fi', 'ನೆಟ್‌ವರ್ಕಿಂಗ್', 10),
  ('cctv', 'CCTV Equipment', 'CCTV ಉಪಕರಣಗಳು', 11),
  ('accessories', 'Accessories', 'ಆಕ್ಸೆಸರೀಸ್', 12);

INSERT OR IGNORE INTO pc_compatibility_rules (id, rule_code, description, rule_type, rule_payload_json) VALUES
  ('rule_socket', 'CPU_MB_SOCKET', 'CPU socket must match motherboard socket and BIOS generation', 'SOCKET', '{"enforced":true}'),
  ('rule_ram', 'RAM_GEN_CAP', 'RAM type (DDR4/DDR5) and capacity must match motherboard limits', 'RAM_TYPE', '{"enforced":true}'),
  ('rule_psu', 'PSU_HEADROOM', 'PSU wattage must exceed peak CPU+GPU+system draw by >= 120W with matching PCIe connectors', 'PSU_HEADROOM', '{"minBufferWatts":120}'),
  ('rule_clearance', 'GPU_CABINET_FIT', 'GPU length and cooler height must fit selected cabinet form factor', 'CLEARANCE', '{"enforced":true}');

INSERT OR IGNORE INTO tech_update_sources (id, name, official_url, is_trusted) VALUES
  ('src_intel', 'Intel Newsroom', 'https://www.intel.com/content/www/us/en/newsroom/home.html', 1),
  ('src_amd', 'AMD Press Releases', 'https://www.amd.com/en/newsroom.html', 1),
  ('src_nvidia', 'NVIDIA Newsroom', 'https://nvidianews.nvidia.com/', 1),
  ('src_ms', 'Microsoft Windows Blog', 'https://blogs.windows.com/', 1),
  ('src_cybertech', 'CYBERTECH Gokak Advisory', 'https://cybertechgokak.pages.dev', 1);
