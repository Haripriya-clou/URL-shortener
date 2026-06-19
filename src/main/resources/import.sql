-- Seed active URLs (total 8 entries)
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (1, 'https://spring.io/projects/spring-boot', 'sprbot', null, TIMESTAMPADD('DAY', -10, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', 20, CURRENT_TIMESTAMP()), true, 45, '192.168.1.10');
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (2, 'https://github.com/Haripriya-clou', 'github', 'mygithub', TIMESTAMPADD('DAY', -15, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', 15, CURRENT_TIMESTAMP()), true, 120, '192.168.1.11');
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (3, 'https://docs.oracle.com/en/java/javase/17/', 'java17', 'java-docs', TIMESTAMPADD('DAY', -5, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', 25, CURRENT_TIMESTAMP()), true, 12, '127.0.0.1');
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (4, 'https://stackoverflow.com', 'stkflo', null, TIMESTAMPADD('DAY', -3, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', 27, CURRENT_TIMESTAMP()), true, 8, '10.0.0.5');
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (5, 'https://medium.com', 'medium', null, TIMESTAMPADD('DAY', -2, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', 28, CURRENT_TIMESTAMP()), true, 25, '172.16.0.4');
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (6, 'https://news.ycombinator.com', 'hnnews', null, TIMESTAMPADD('DAY', -1, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', 29, CURRENT_TIMESTAMP()), true, 3, '192.168.1.5');
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (7, 'https://refactoring.guru', 'refgur', null, TIMESTAMPADD('DAY', -4, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', 26, CURRENT_TIMESTAMP()), true, 19, '192.168.1.6');
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (8, 'https://regex101.com', 'regexx', null, TIMESTAMPADD('DAY', -6, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', 24, CURRENT_TIMESTAMP()), true, 5, '192.168.1.7');

-- Seed expired URLs (total 2 entries to demonstrate 410 Gone behavior)
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (9, 'https://archived-blog.com/old-post', 'expir1', null, TIMESTAMPADD('DAY', -40, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', -10, CURRENT_TIMESTAMP()), true, 0, '192.168.1.20');
INSERT INTO url_mappings (id, original_url, short_code, custom_alias, created_at, expires_at, is_active, total_clicks, created_by_ip) VALUES (10, 'https://expired-link.org', 'deact1', null, TIMESTAMPADD('DAY', -20, CURRENT_TIMESTAMP()), TIMESTAMPADD('DAY', 10, CURRENT_TIMESTAMP()), false, 0, '192.168.1.21');

-- Seed click events for mappings
-- Mapping 1: sprbot (ID 1)
INSERT INTO click_events (id, clicked_at, ip_address, referer, user_agent, url_mapping_id) VALUES (1, TIMESTAMPADD('DAY', -5, CURRENT_TIMESTAMP()), '192.168.1.100', 'https://google.com', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0', 1);
INSERT INTO click_events (id, clicked_at, ip_address, referer, user_agent, url_mapping_id) VALUES (2, TIMESTAMPADD('DAY', -4, CURRENT_TIMESTAMP()), '192.168.1.101', 'https://twitter.com', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) Safari/15.6.1', 1);

-- Mapping 2: github (ID 2)
INSERT INTO click_events (id, clicked_at, ip_address, referer, user_agent, url_mapping_id) VALUES (3, TIMESTAMPADD('DAY', -10, CURRENT_TIMESTAMP()), '192.168.1.102', 'https://github.com', 'Mozilla/5.0 (Linux; Android 10) Chrome/120.0.0.0 Mobile', 2);
INSERT INTO click_events (id, clicked_at, ip_address, referer, user_agent, url_mapping_id) VALUES (4, TIMESTAMPADD('DAY', -8, CURRENT_TIMESTAMP()), '192.168.1.103', 'https://linkedin.com', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Edge/120.0.0.0', 2);

-- Adjust/restart schema auto-increment sequences to prevent collision on new records insertion
ALTER TABLE url_mappings ALTER COLUMN id RESTART WITH 11;
ALTER TABLE click_events ALTER COLUMN id RESTART WITH 5;
