-- Ensures the PostGIS extension is active on the empty database
CREATE EXTENSION IF NOT EXISTS postgis;

-- =========================================================================
-- HIGH-PERFORMANCE SPATIAL INDEXES (GIST)
-- =========================================================================

-- GIST index for the London boroughs (converting jsonb to geometry)
CREATE INDEX IF NOT EXISTS idx_london_boundaries_geojson
    ON london_boundaries USING GIST (ST_GeomFromGeoJSON(geojson_geometry::text));

-- Dynamic spatial GIST index for fuel stations (via latitude/longitude)
CREATE INDEX IF NOT EXISTS idx_cma_gas_stations_point
    ON cma_gas_stations USING GIST (ST_MakePoint(longitude, latitude));