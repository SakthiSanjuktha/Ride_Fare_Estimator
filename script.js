// Global chart instances
let fareComponentsChart = null;
let timeBasedChart = null;
let multiMetricChart = null;

// API Base URL
const API_BASE = 'http://localhost:8081';

// All Tamil Nadu cities (matches backend list)
const cities = [
    "Chennai", "Coimbatore", "Madurai", "Tiruchirappalli", "Salem", "Tirunelveli",
    "Tiruppur", "Vellore", "Erode", "Thoothukkudi", "Thanjavur", "Dindigul",
    "Ranipet", "Sivakasi", "Karur", "Kanchipuram", "Kumbakonam", "Nagercoil",
    "Tiruvannamalai", "Pollachi", "Ariyalur", "Chengalpattu", "Cuddalore",
    "Dharmapuri", "Kallakurichi", "Kanyakumari", "Krishnagiri", "Mayiladuthurai",
    "Nagapattinam", "Namakkal", "Nilgiris (Ooty)", "Perambalur", "Pudukkottai",
    "Ramanathapuram", "Sivaganga", "Tenkasi", "Theni", "Thiruvallur", "Thiruvarur",
    "Virudhunagar", "Arakkonam", "Ambur", "Arani", "Attur", "Avadi", "Bhavani",
    "Chidambaram", "Coonoor", "Gobichettipalayam", "Gudiyatham", "Hosur",
    "Karaikudi", "Kovilpatti", "Kumarapalayam", "Madukkarai", "Mannargudi",
    "Mettupalayam", "Mettur", "Neyveli", "Palani", "Palladam", "Panruti",
    "Rajapalayam", "Rasipuram", "Sankarankovil", "Sathyamangalam", "Tambaram",
    "Tiruchengode", "Tirupathur", "Tindivanam", "Tiruttani", "Udumalaipettai",
    "Usilampatti", "Vaniyambadi", "Viluppuram", "Virudhachalam", "Walajapet",
    "Alandur", "Aruppukkottai", "Bodinayakanur", "Chinnamanur", "Devakottai",
    "Dharapuram", "Gingee", "Gudalur", "Harur", "Ilayangudi", "Jayankondam",
    "Kadayanallur", "Kadaladi", "Kamuthi", "Karaikkudi", "Kayathar", "Kilvelur",
    "Kotagiri", "Kulithalai", "Kuzhithurai", "Manapparai", "Marakkanam",
    "Oddanchatram", "Pallapalayam", "Paramakudi", "Pattukkottai", "Pennagaram",
    "Perundurai", "Polur", "Radhapuram", "Sankarapuram", "Sendamangalam",
    "Sholingur", "Sirkali", "Sivagiri", "Srivilliputhur", "Surandai",
    "Suriyampalayam", "Thammampatti", "Thuraiyur", "Tirumangalam", "Tiruverkadu",
    "Tiruvottiyur", "Uthangarai", "Vasudevanallur", "Vedaranyam", "Velankanni",
    "Vembakkam", "Vridhachalam", "Wandiwash"
].sort();

// Initialize on DOM load
document.addEventListener('DOMContentLoaded', () => {
    populateCityDropdowns();
    setDefaultDateTime();
    checkSparkStatus();
    
    document.getElementById('fareForm').addEventListener('submit', handleFormSubmit);
});

// Populate city dropdowns
function populateCityDropdowns() {
    const pickupSelect = document.getElementById('pickupCity');
    const dropoffSelect = document.getElementById('dropoffCity');
    
    cities.forEach(city => {
        const option1 = document.createElement('option');
        option1.value = city;
        option1.textContent = city;
        pickupSelect.appendChild(option1);
        
        const option2 = document.createElement('option');
        option2.value = city;
        option2.textContent = city;
        dropoffSelect.appendChild(option2);
    });
    
    // Set default values
    pickupSelect.value = 'Chennai';
    dropoffSelect.value = 'Coimbatore';
}

// Set default datetime to now
function setDefaultDateTime() {
    const now = new Date();
    const dateTimeString = now.toISOString().slice(0, 16);
    document.getElementById('pickupDatetime').value = dateTimeString;
}

// Check Spark status
async function checkSparkStatus() {
    try {
        const response = await fetch(`${API_BASE}/api/spark-status`);
        const data = await response.json();
        
        const statusText = document.querySelector('.status-text');
        const statusIndicator = document.querySelector('.status-indicator');
        
        statusText.textContent = 'Spark Active';
        statusIndicator.style.background = '#4caf50';
    } catch (error) {
        console.error('Spark status check failed:', error);
        const statusText = document.querySelector('.status-text');
        const statusIndicator = document.querySelector('.status-indicator');
        
        statusText.textContent = 'Spark Offline';
        statusIndicator.style.background = '#f44336';
    }
}

// Handle form submission
async function handleFormSubmit(e) {
    e.preventDefault();
    
    const button = document.getElementById('estimateBtn');
    const btnText = button.querySelector('.btn-text');
    const loader = button.querySelector('.btn-loader');
    
    // Show loading
    button.disabled = true;
    btnText.textContent = 'Calculating...';
    loader.style.display = 'inline-block';
    
    // Get form data
    const pickupDatetime = document.getElementById('pickupDatetime').value;
    const formattedDatetime = pickupDatetime.replace('T', ' ') + ':00';
    
    const requestData = {
        pickup_city: document.getElementById('pickupCity').value,
        dropoff_city: document.getElementById('dropoffCity').value,
        passenger_count: parseInt(document.getElementById('passengerCount').value),
        pickup_datetime: formattedDatetime
    };
    
    try {
        const response = await fetch(`${API_BASE}/api/predict`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(requestData)
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.error || 'Prediction failed');
        }
        
        const data = await response.json();
        displayResults(data, requestData);
        
    } catch (error) {
        console.error('Error:', error);
        alert(`Error: ${error.message}. Please ensure the server is running.`);
    } finally {
        button.disabled = false;
        btnText.textContent = 'See prices';
        loader.style.display = 'none';
    }
}

// Display results
function displayResults(data, requestData) {
    // Hide no results, show results
    document.getElementById('noResults').style.display = 'none';
    document.getElementById('resultsContent').style.display = 'block';
    
    // Trip summary
    document.getElementById('distanceDisplay').textContent = `${data.trip_details.distance.toFixed(1)} km`;
    document.getElementById('passengersDisplay').textContent = requestData.passenger_count;
    
    // Format time
    const hour = data.trip_details.hour;
    let timeOfDay = '';
    if (hour >= 5 && hour < 12) timeOfDay = `Morning (${hour}:00)`;
    else if (hour >= 12 && hour < 17) timeOfDay = `Afternoon (${hour}:00)`;
    else if (hour >= 17 && hour < 21) timeOfDay = `Evening (${hour}:00)`;
    else timeOfDay = `Night (${hour}:00)`;
    document.getElementById('timeDisplay').textContent = timeOfDay;
    
    // Fare amount
    document.getElementById('fareAmount').textContent = `₹${Math.round(data.predicted_fare)}`;
    
    // Breakdown
    document.getElementById('baseFareDisplay').textContent = `₹${data.fare_breakdown.base_fare.toFixed(2)}`;
    document.getElementById('distanceFareDisplay').textContent = `₹${data.fare_breakdown.distance_fare.toFixed(2)}`;
    document.getElementById('timeSurchargeDisplay').textContent = `₹${data.fare_breakdown.time_surcharge.toFixed(2)}`;
    document.getElementById('totalFareDisplay').textContent = `₹${Math.round(data.predicted_fare)}`;
    
    // Surge
    const surgeItem = document.getElementById('surgeItem');
    if (data.fare_breakdown.surge_multiplier > 1.0) {
        surgeItem.style.display = 'flex';
        document.getElementById('surgeDisplay').textContent = `${data.fare_breakdown.surge_multiplier.toFixed(2)}x`;
    } else {
        surgeItem.style.display = 'none';
    }
    
    // Create/update charts
    createCharts(data, requestData);
    
    // Smooth scroll to results
    document.getElementById('resultsPanel').scrollIntoView({ 
        behavior: 'smooth',
        block: 'start'
    });
}

// Create/update charts
function createCharts(data, requestData) {
    const baseFare = data.fare_breakdown.base_fare;
    const distanceFare = data.fare_breakdown.distance_fare;
    const timeSurcharge = data.fare_breakdown.time_surcharge;
    const totalFare = data.predicted_fare;
    const distance = data.trip_details.distance;
    const surgeMultiplier = data.fare_breakdown.surge_multiplier;
    const passengerCount = requestData.passenger_count;
    const hour = data.trip_details.hour;
    
    // Destroy existing charts if they exist
    if (fareComponentsChart) fareComponentsChart.destroy();
    if (timeBasedChart) timeBasedChart.destroy();
    if (multiMetricChart) multiMetricChart.destroy();
    
    // 1. Vertical Bar Chart - Fare Components Breakdown
    const fareCtx = document.getElementById('fareComponentsChart').getContext('2d');
    fareComponentsChart = new Chart(fareCtx, {
        type: 'bar',
        data: {
            labels: ['Base Fare', 'Distance Fare', 'Time Surcharge', 'Weekend Surge'],
            datasets: [{
                label: 'Fare Amount (₹)',
                data: [
                    baseFare, 
                    distanceFare, 
                    timeSurcharge,
                    surgeMultiplier > 1.0 ? (totalFare - (baseFare + distanceFare + timeSurcharge)) : 0
                ],
                backgroundColor: [
                    'rgba(54, 162, 235, 0.8)',  // Blue
                    'rgba(255, 99, 132, 0.8)',   // Red
                    'rgba(255, 206, 86, 0.8)',   // Yellow
                    'rgba(75, 192, 192, 0.8)'    // Teal
                ],
                borderColor: [
                    'rgba(54, 162, 235, 1)',
                    'rgba(255, 99, 132, 1)',
                    'rgba(255, 206, 86, 1)',
                    'rgba(75, 192, 192, 1)'
                ],
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: false
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return `₹${context.raw.toFixed(2)}`;
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return '₹' + value;
                        }
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                },
                x: {
                    grid: {
                        display: false
                    }
                }
            }
        }
    });
    
    // 2. Line Chart - Time-Based Pricing Analysis
    const timeCtx = document.getElementById('timeBasedChart').getContext('2d');
    
    // Generate time-based data for analysis
    const timeLabels = ['Night', 'Morning', 'Afternoon', 'Evening'];
    const timeData = [
        baseFare + (distanceFare * 0.8) + (baseFare * 0.3),  // Night: Lower distance rate, small surcharge
        baseFare + distanceFare + (baseFare * 0.2),           // Morning: Normal rate + small surcharge
        baseFare + distanceFare,                              // Afternoon: Base rate
        baseFare + distanceFare + (baseFare * 0.2)            // Evening: Normal rate + small surcharge
    ];
    
    // Add current fare point
    let currentTimeLabel = 'Current';
    if (hour >= 5 && hour < 12) currentTimeLabel = 'Morning (Current)';
    else if (hour >= 12 && hour < 17) currentTimeLabel = 'Afternoon (Current)';
    else if (hour >= 17 && hour < 21) currentTimeLabel = 'Evening (Current)';
    else currentTimeLabel = 'Night (Current)';
    
    timeLabels.push(currentTimeLabel);
    timeData.push(totalFare);
    
    timeBasedChart = new Chart(timeCtx, {
        type: 'line',
        data: {
            labels: timeLabels,
            datasets: [{
                label: 'Estimated Fare (₹)',
                data: timeData,
                fill: false,
                borderColor: 'rgb(153, 102, 255)',
                backgroundColor: 'rgba(153, 102, 255, 0.2)',
                tension: 0.3,
                pointBackgroundColor: function(context) {
                    const index = context.dataIndex;
                    return index === timeLabels.length - 1 ? 'rgb(255, 99, 132)' : 'rgb(153, 102, 255)';
                },
                pointRadius: function(context) {
                    const index = context.dataIndex;
                    return index === timeLabels.length - 1 ? 8 : 5;
                },
                pointHoverRadius: 10
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: true,
                    position: 'top'
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return `₹${context.raw.toFixed(2)}`;
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return '₹' + value;
                        }
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                }
            }
        }
    });
    
    // 3. Radar Chart - Multi-Metric Comparison
    const radarCtx = document.getElementById('multiMetricChart').getContext('2d');
    multiMetricChart = new Chart(radarCtx, {
        type: 'radar',
        data: {
            labels: [
                'Base Cost', 
                'Distance Impact', 
                'Time Factor', 
                'Passenger Load', 
                'Weekend Premium'
            ],
            datasets: [{
                label: 'Fare Metrics',
                data: [
                    (baseFare / totalFare) * 100,
                    (distanceFare / totalFare) * 100,
                    (timeSurcharge / totalFare) * 100,
                    (passengerCount / 6) * 100,
                    surgeMultiplier > 1.0 ? 100 : 0
                ],
                fill: true,
                backgroundColor: 'rgba(255, 99, 132, 0.2)',
                borderColor: 'rgb(255, 99, 132)',
                pointBackgroundColor: 'rgb(255, 99, 132)',
                pointBorderColor: '#fff',
                pointHoverBackgroundColor: '#fff',
                pointHoverBorderColor: 'rgb(255, 99, 132)'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: false
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return `${context.raw.toFixed(1)}%`;
                        }
                    }
                }
            },
            scales: {
                r: {
                    angleLines: {
                        display: true
                    },
                    suggestedMin: 0,
                    suggestedMax: 100,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        },
                        backdropColor: 'transparent'
                    }
                }
            }
        }
    });
}

// Refresh Spark status every 30 seconds
setInterval(checkSparkStatus, 30000);
