import React, { useEffect, useState } from 'react'
import { getActivityById } from '../services/api';
import { useParams } from 'react-router-dom';

function ActivityDetail() {

  const { id } = useParams();
  const [activity, setActivity] = useState(null);

  useEffect(() => {
    const fetchActivity = async () => {
      try {
        const response = await getActivityById(id);
        setActivity(response.data);
      } catch (error) {
        console.error("Error fetching activity:", error);
      }
    };

    fetchActivity();
  }, [id]);

  if (!activity) {
    return <p>Loading activity details...</p>;
  }

  return (
    <div>
      {activity ? (
        <div>
          <h2>{activity.type}</h2>
          <p>Duration: {activity.duration} minutes</p>
          <p>Calories Burned: {activity.caloriesBurned} KCal</p>
        </div>
      ) : (
        <p>Activity not found.</p>
      )}
    </div>
  )
}

export default ActivityDetail