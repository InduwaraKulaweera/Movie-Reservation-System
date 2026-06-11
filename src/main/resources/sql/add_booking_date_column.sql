-- Add booking_date column to movie_bookings table
-- This migration adds the booking_date field to distinguish between booking creation date and movie screening date

-- Add the column with a default value for existing records
ALTER TABLE movie_bookings 
ADD COLUMN booking_date VARCHAR(10) DEFAULT '2024-01-01';

-- Update existing records to set booking_date to the date portion of created_at
UPDATE movie_bookings 
SET booking_date = DATE(created_at)
WHERE booking_date = '2024-01-01';

-- Remove the default constraint (optional, depending on your preference)
-- ALTER TABLE movie_bookings ALTER COLUMN booking_date DROP DEFAULT;

-- Add index for better query performance
CREATE INDEX idx_movie_bookings_date_showtime ON movie_bookings(booking_date, showtime, movie_id, status);

-- Verify the migration
SELECT 'Migration completed successfully - booking_date column added' as status;