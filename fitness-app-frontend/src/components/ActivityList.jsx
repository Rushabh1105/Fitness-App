import { Card, CardContent, Grid, Typography } from '@mui/material'
import React, { useEffect } from 'react'
import { useNavigate } from 'react-router-dom';
import { getActivities } from '../services/api';

function ActivityList() {

  const [activities, setActivities] = React.useState([]);
  const navigate = useNavigate();

  const fetchActivities = async () => {
    try {
      const response = await getActivities();
      setActivities(response.data);
    } catch (error) {
      console.error("Error fetching activities:", error);
    }
  }

  useEffect(() => {
    fetchActivities();
  }, [])


  return (
    <Grid
      container
      spacing={2}
      sx={{ p: 2, border: "2px solid grey", mt: 2 }}
    >
      {
        activities.map((activity) => (
          <Grid
            container
            spacing={{ xs: 2, md: 3 }}
            columns={{ xs: 4, sm: 8, md: 12 }}
          >
            <Card sx={{cursor: 'pointer'}} onClick={() => navigate(`/activities/${activity.id}`)}>
              <CardContent>
                <Typography variant="h5">
                  {activity.type}
                </Typography>
                <Typography color="text.secondary">
                  Duration: {activity.duration} minutes
                </Typography>
                <Typography color="text.secondary">
                  Calories: {activity.caloriesBurned} KCal
                </Typography>
              </CardContent>
            </Card>
          </Grid>
        ))
      }
    </Grid>
  )
}

export default ActivityList