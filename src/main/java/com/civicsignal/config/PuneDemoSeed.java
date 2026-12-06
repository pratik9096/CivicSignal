package com.civicsignal.config;
import com.civicsignal.model.*;
import com.civicsignal.repository.IssueRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
@Configuration
public class PuneDemoSeed {
    @Bean ApplicationRunner seedPuneIssues(IssueRepository issues){return args->{
        if(issues.count()!=0){issues.findAll().forEach(i->{if(!"CivicSignal Demo".equalsIgnoreCase(i.getReporterName()))return;double[] point=pointFor(i.getLocation());if(i.getLatitude()==null&&point!=null)i.setLatitude(point[0]);if(i.getLongitude()==null&&point!=null)i.setLongitude(point[1]);});issues.flush();return;}
        add(issues,"Pothole near Nal Stop","A wide pothole has opened near the bus stop and is difficult to avoid during evening traffic.","Roads & potholes","Karve Road, Kothrud","CivicSignal Demo",IssueStatus.REPORTED,18.5074,73.8077);
        add(issues,"Streetlight out on Baner Road","Two streetlights beside the footpath have not been working this week.","Street lighting","Baner Road, Baner","CivicSignal Demo",IssueStatus.UNDER_REVIEW,18.5590,73.7868);
        add(issues,"Waterlogging near Hadapsar Gadital","Rainwater is collecting across the service lane and making the crossing difficult for pedestrians.","Water & drainage","Hadapsar Gadital, Hadapsar","CivicSignal Demo",IssueStatus.IN_PROGRESS,18.5018,73.9270);
        add(issues,"Overflowing public bin","The public bin is full and waste is spreading onto the footpath.","Waste & sanitation","Paud Road, Kothrud","CivicSignal Demo",IssueStatus.REPORTED,18.5074,73.8077);
        add(issues,"Broken footpath tiles","Several loose tiles create a trip hazard beside the bus stop.","Public spaces","Jangli Maharaj Road, Shivajinagar","CivicSignal Demo",IssueStatus.UNDER_REVIEW,18.5236,73.8478);
        add(issues,"Leaking water pipe","Water has been flowing from a roadside pipe onto the pavement since yesterday.","Water & drainage","ITI Road, Aundh","CivicSignal Demo",IssueStatus.RESOLVED,18.5514,73.8078);
    };}
    private static void add(IssueRepository repo,String title,String description,String category,String location,String reporter,IssueStatus status,double latitude,double longitude){Issue i=new Issue();i.setTitle(title);i.setDescription(description);i.setCategory(category);i.setLocation(location);i.setReporterName(reporter);i.setStatus(status);i.setImageUrl(photo(category));i.setLatitude(latitude);i.setLongitude(longitude);repo.save(i);}
    private static double[] pointFor(String location){String value=location.toLowerCase();if(value.contains("karve")||value.contains("paud")||value.contains("kothrud"))return new double[]{18.5074,73.8077};if(value.contains("baner"))return new double[]{18.5590,73.7868};if(value.contains("hadapsar"))return new double[]{18.5018,73.9270};if(value.contains("jangli")||value.contains("shivajinagar"))return new double[]{18.5236,73.8478};if(value.contains("aundh")||value.contains("iti road"))return new double[]{18.5514,73.8078};return null;}
    private static String photo(String category){
        String id=switch(category){
            case "Roads & potholes" -> "1470770841072-f978cf4d019e";
            case "Street lighting" -> "1519608487953-e999c86e7455";
            case "Water & drainage" -> "1507525428034-b723cf961d3e";
            case "Waste & sanitation" -> "1444723121867-7a241cacace9";
            default -> "1480714378408-67cf0d13bc1b";
        };
        return "https://images.unsplash.com/photo-"+id+"?auto=format&fit=crop&w=1200&q=80";
    }
}
