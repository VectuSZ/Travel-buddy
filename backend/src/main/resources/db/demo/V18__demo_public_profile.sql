INSERT INTO traveler_profiles(user_id,display_name,age,age_updated_at,languages,travel_styles,version,created_at,updated_at)
VALUES ('33333333-3333-4333-8333-333333333333','Mira Demo',30,CURRENT_DATE,ARRAY['pl','en'],ARRAY['trekking'],1,now(),now())
ON CONFLICT(user_id) DO NOTHING;
