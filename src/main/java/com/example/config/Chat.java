package com.example.config;

import com.corundumstudio.socketio.AckRequest;
import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.DataListener;
import com.example.config.SocketIoConfig;
import com.example.dto.ChatMessage;
import com.example.dto.GroupMessageDto;
import com.example.dto.RequestDto;
import com.example.dto.ResponseDto;
import com.example.dto.RoomRequestDto;
import com.example.dto.SendToMultipleUsersDto;
import com.example.entity.RequestEntity;
import com.example.entity.RequestStatus;
import com.example.entity.RoomEntity;
import com.example.entity.RoomMembersEntity;
import com.example.entity.UsersEntity;
import com.example.repository.RequestRepository;
import com.example.repository.RoomMembersRepository;
import com.example.repository.RoomRepository;
import com.example.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
@Slf4j
public class Chat {

    private final SocketIOServer server;
    private RequestRepository requestRepository;
    private UserRepository userRepository;
    private RoomRepository roomRepository;
    private RoomMembersRepository roomMemberRepository;
    public Chat(SocketIOServer server,RequestRepository requestRepository,UserRepository userRepository,RoomRepository roomRepository,RoomMembersRepository roomMemberRepository) {
        this.server = server;
        this.requestRepository=requestRepository;
        this.userRepository=userRepository;
        this.roomRepository=roomRepository;
        this.roomMemberRepository=roomMemberRepository;
        
        this.server.addEventListener("Send_Request",RequestDto.class, (SocketIOClient client, RequestDto data, AckRequest ack) -> {
        	log.info("Request id {} from {} to {} status {}",
        	         data.getId(), data.getSender(),
        	         data.getReceiver(), data.getStatus());
        	//Optional<RequestEntity> accepted = requestRepository.findBySenderIdAndRecieverIdAndStatus(data.getSender(),data.getReceiver(),RequestStatus.ACCEPTED);
        	 if(!requestRepository.areFriends(data.getSender(),data.getReceiver())) {
        		 UUID targetSessionId = SocketIoConfig.userSessions.get(data.getReceiver());

                 if (targetSessionId != null) {
                	 Optional<UsersEntity> sender = userRepository.findById(data.getSender());
                	 Optional<UsersEntity> receiver = userRepository.findById(data.getReceiver());
                	 if(sender.isPresent() && receiver.isPresent()) {
                		 RequestEntity re=new RequestEntity();
                		 re.setSender(sender.get());
                		 re.setReceiver(receiver.get());
                		 re.setStatus(RequestStatus.REQUESTED);
                		 RequestEntity save = requestRepository.save(re);
	                     server.getClient(targetSessionId).sendEvent("Receive_Request", " Friendship request recived from id:"+save.getSender().getId()+" ,name:"+ save.getSender().getName()+" with requestId;"+save.getId());
	                     if (ack.isAckRequested()) {
	                         ack.sendAckData("Request Sent!");
	                     }
                	 }
                	 else {
                		 if(ack.isAckRequested()) {
                		 ack.sendAckData("Sender or receiver does not exist");
                		 }
                	}
                 } else {
                     if (ack.isAckRequested()) {
                         ack.sendAckData("User is offline");
                     }
                 }
        	 }
        	 else {
        		 if(ack.isAckRequested()) {
        		 ack.sendAckData("You are already frinds");
        	 }}
        });
        
        this.server.addEventListener("Friend_request_reply",ResponseDto.class, (SocketIOClient client, ResponseDto data, AckRequest ack) -> {
       	 log.info("Request id {} accepted {}",data.getId(), data.getStatus());
       	 Optional<RequestEntity> requestExist = requestRepository.findByIdAndStatus(data.getId(),RequestStatus.REQUESTED);
       	 	if(requestExist.isPresent()) {
       		 UUID targetSessionId = SocketIoConfig.userSessions.get(requestExist.get().getSender().getId());

                if (targetSessionId != null) {
                	RequestEntity requestEntity = requestExist.get();
                	requestEntity.setStatus(data.getStatus());
                	RequestEntity save = requestRepository.save(requestEntity);
                    server.getClient(targetSessionId).sendEvent("Friend_request_reply","User with id:"+save.getReceiver().getId()+" ,name:"+ save.getReceiver().getName()+" "+data.getStatus()+" your request");
                    if (ack.isAckRequested()) {
                    	if(data.getStatus().equals(RequestStatus.ACCEPTED)) {
                        ack.sendAckData("Request Accepted!");}
                    	else {
                    		 ack.sendAckData("Request Rejected!");
                    	}
                    }
                } else {
                    if (ack.isAckRequested()) {
                        ack.sendAckData("User is offline");
                    }
                }
       	 }
       	 else {
    		 if(ack.isAckRequested()) {
    		 ack.sendAckData("No such request found");
    		 }
    	}
       });
        
//        this.server.addEventListener("Reject_Request",ResponseDto.class, (SocketIOClient client, ResponseDto data, AckRequest ack) -> {
//          	 log.info("Request id {} rejected {} ",data.getId(), data.getStatus());
//          	 Optional<RequestEntity> requestExist = requestRepository.findByIdAndStatus(data.getId(),RequestStatus.REQUESTED);
//          	 	if(requestExist.isPresent()) {
//          		 UUID targetSessionId = SocketIoConfig.userSessions.get(requestExist.get().getSender());
//
//                   if (targetSessionId != null) {
//                   	RequestEntity requestEntity = requestExist.get();
//                   	requestEntity.setStatus(RequestStatus.REJECTED);
//                   	RequestEntity save = requestRepository.save(requestEntity);
//                       server.getClient(targetSessionId).sendEvent("Reject_Request", save);
//                       if (ack.isAckRequested()) {
//                           ack.sendAckData("Request Rejected!");
//                       }
//                   } else {
//                       if (ack.isAckRequested()) {
//                           ack.sendAckData("User is offline");
//                       }
//                   }
//          	 }
//          	  else {
//         		 if(ack.isAckRequested()) {
//         		 ack.sendAckData("No such request found");
//         		 }
//         	}
//          });
//        
        // Explicitly define types in the lambda: (SocketIOClient client, ChatMessage data, AckRequest ack)
        this.server.addEventListener("send_message", ChatMessage.class, (SocketIOClient client, ChatMessage data, AckRequest ack) -> {
            
            log.info("Message from {} to {}: {}", data.getSender(), data.getTarget(), data.getMessage());

            UUID targetSessionId = SocketIoConfig.userSessions.get(data.getTarget());

            if (targetSessionId != null) {
            	if(requestRepository.areFriends(data.getSender(),data.getTarget())) {
	                server.getClient(targetSessionId).sendEvent("receive_message", data);
	                if (ack.isAckRequested()) {
	                    ack.sendAckData("Message Sent!");
	                }
	            }
            	 else {
            		 if(ack.isAckRequested()) {
            		 ack.sendAckData("You are not friends");
            		 }
            	}
            } else {
                if (ack.isAckRequested()) {
                    ack.sendAckData("User is offline");
                }
            }
        });
        
	 this.server.addEventListener("Create_Room", RoomRequestDto.class, (SocketIOClient client, RoomRequestDto data, AckRequest ack) -> {
	            Optional<UsersEntity> byId = userRepository.findById(data.getCreated_by());
	            if(byId.isPresent()) {
	            log.info("Group {} created by {} ", data.getName(),data.getCreated_by());
	            
	            UUID targetSessionId = SocketIoConfig.userSessions.get(data.getCreated_by());
	
	            if (targetSessionId != null) {
	            		RoomEntity room=new RoomEntity();
	            		room.setName(data.getName());
	            		room.setCreator(byId.get());
		                RoomEntity save = roomRepository.save(room);
		                RoomMembersEntity mem=new RoomMembersEntity();
	                	mem.setRoom(room);
	                	mem.setUser(byId.get());
	                	roomMemberRepository.save(mem);
		                client.joinRoom(data.getName()+save.getId());
		                for(Long users:data.getUsers()) {
		                	Optional<UsersEntity> user = userRepository.findById(users);
		                	if(user.isPresent()) {
		                	RoomMembersEntity member=new RoomMembersEntity();
		                	member.setRoom(room);
		                	member.setUser(user.get());
		                	roomMemberRepository.save(member);
		                	UUID targetSessionId1 = SocketIoConfig.userSessions.get(users);
		    	            if (targetSessionId1 != null) {
		    	            	server.getClient(targetSessionId1)
		    	            		  .joinRoom(data.getName()+save.getId());
		    	            	server.getClient(targetSessionId1).sendEvent("added_to_group",save.getName());
		    	            }
		                	}
		                }
		                if (ack.isAckRequested()) {
		                    ack.sendAckData("Group craeted!");
		                }
		            
	            	
	            } else {
	                if (ack.isAckRequested()) {
	                    ack.sendAckData("User is offline");
	                }
	            }
	        }
	 		else {
             if (ack.isAckRequested()) {
                 ack.sendAckData("User not found");
             }
	     }
	 } );
	 
	 this.server.addEventListener("send_group_message", GroupMessageDto.class, (SocketIOClient client, GroupMessageDto data, AckRequest ack) -> {
         
         log.info("Message from {} to group {}", data.getSender(), data.getGroupId());
         
        	 if(roomMemberRepository.existsByRoomIdAndUserId(data.getGroupId(),data.getSender())) {
        		 Optional<RoomEntity> room = roomRepository.findById(data.getGroupId());
        		 server.getRoomOperations(room.get().getName()+room.get().getId())
        		 		.sendEvent("receive_group_message","Message:"+data.getMessage()+" by:"+data.getSender());
	                if (ack.isAckRequested()) {
	                    ack.sendAckData("Message Sent!");
	                }
	            
		         	 
        	}
        	 else {
                 if (ack.isAckRequested()) {
                     ack.sendAckData("You are not in this group");
                 }
             }
         
     });
	 
this.server.addEventListener("send_message_to_multiple_users", SendToMultipleUsersDto.class, (SocketIOClient client, SendToMultipleUsersDto data, AckRequest ack) -> {
         
         log.info("Message from {} to users {}", data.getSender(), data.getUsers());
         for(Long user:data.getUsers()) {
	          UUID targetSessionId = SocketIoConfig.userSessions.get(user);
	          if (targetSessionId != null) {
	        	  server.getClient(targetSessionId)
	        	  		.sendEvent("receive_message","Message:"+data.getMessage()+" ,sent by:"+data.getSender());
	          }
         }
	     if (ack.isAckRequested()) {
	       ack.sendAckData("Message Sent!");
	     }
	            
		         	 
        	
        	 
         
     });
    }
}