

void Geoffrey object# (0x423) ()
{

	var party = UI_get_party_list();
	var player_name = getAvatarName();
	var polite_title = getPoliteTitle();
	var hour = UI_game_hour();
	var partynum = UI_get_array_size(party);
	var bark;
	var player_is_female;
	var greeting; //When addressing party as plural or singular
	var avatar_bark;
	var npc_bark;
	var time_of_day = timeFunction(hour);
	var schedule = UI_get_schedule_type(item); //use for schedule specific convos
	var current_schedule = schedule; 
	
	//READ flag used to initiate conversations via TALK
	var started_talking = UI_get_item_flag(item, READ);

	if (player_is_female) //
	{
	//	noun = "  ";
	//	title = "madame";
	}
	else 
	{
	//	noun = " ";
	//	title = " ";
	}
	
	//determine single/plural greeting
	if (partynum > 1)
		greeting = "friends"; 
	else greeting = "friend"; //Avatar is solo
	

	if (event == DOUBLECLICK)
	{
		//Avatar and NPC greeting barks
		var av_1st_greet = "@A moment, friend.@";
		var npc_1st_greet = "@Tis good to see thee, Avatar..@";
				
		var av_2nd_greet  = "@Geoffrey..@";
		var npc_2nd_greet = "@How may I be of assistance?@";	
		
		//call convo script
		startConvo(item, av_1st_greet, npc_1st_greet, av_2nd_greet, npc_2nd_greet); 
	}
	
	if (started_talking)
	{
		UI_run_schedule(item);// to prvent circular conversation
		if (!UI_get_item_flag(LORD_BRITISH, MET))
		{
			item.say("You see a tall, handsome man.");			
			item.say("@Thou hadst best speak to Lord British before aught else.@");
			UI_clear_item_flag(item, MET);
			UI_clear_item_flag(item, READ);
			var avatar_goodbye = "@Goodbye..@";
			var npc_goodbye = "@Speak to our liege first.@";
				
			//function that is called, do not change this:
			sayGoodbye(item, npc_goodbye, avatar_goodbye);
			return;
		}
				
		if (!UI_get_item_flag(item, MET))
		{
			item.say("You see a tall, handsome man.");
			item.say("@I'm glad to see thee, " + player_name + ". Perhaps thou canst prevail where others could not. I sent a party of ten to recapture the Shrine of Compassion from the gargoyles. Alas, they failed dismally.@");
			item.say("@The survivors are recuperating in the town of Cove. Thou wouldst do well to speak with them first. Mayhap they learned something which might aid thee.@");
			item.say("@I must confess I fear the worst. The gargoyles are such powerful foes, and they are spreading so fast...@");
			item.say("@Perhaps the end of the realm is nigh. Good luck, and my prayers go with thee.@");
			var avatar_goodbye = "@Goodbye..@";
			var npc_goodbye = "@Good luck, Avatar.@";
				
			//function that is called, do not change this:
			sayGoodbye(item, npc_goodbye, avatar_goodbye);
			
			return;
		}
		else 
		{
		
		//	if (!UI_get_item_flag(GERTAN, MET))
		//	{
				item.say("@Best not waste time talking...@");
				item.say("@Who knows what acts of villainy the gargoyles are comitting even as we speak? I hope you've had a chance to visit Cove and speak with Gertan.@");
				UI_run_schedule(item);
				var avatar_goodbye = "@Goodbye..@";
				var npc_goodbye = "@Speak with Gertan..@";
				sayGoodbye(item, npc_goodbye, avatar_goodbye);
				return;
		//	}
		//	else
		//		item.say("@Good " + time_of_day + " , Avatar. How may I be of assistance?@");
				
		}	
		
		//standard conversation options
		var options = ["name", "job", "bye", "Gertan"];
		
		/*Variable conversation options based on global flags or people met. Remove if none/////	
			if (gflags[GLOBAL_FLAG_HERE])
				add("Insert Convo topic here");
		*/	

		/* Conversation options based on MET flag of other npc's - delete all if not used
			if (UI_get_item_flag(NPCNAME, MET))
				add ("NPC name");
		*/


	/////////////////////////////////////////////////////////////////////
	// Main conversation thread
    //
	/////////////////////////////////////////////////////////////////////
		converse(options)
		{
			case "name"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");

				add(["blank"]); 

			case "job"(remove):
				say("@blank.@");
				say("@blank.@");
				say("@blank.@");
				say("@blank.@");
				add(["blank", "blank"]); 

			case "Gertan"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "blank"(remove): 
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				say("@blank@*");
				add(["blank", "blank"]); 


			case "bye":
				say("@Goodbye text if you want, otherwise delete for SI style goodbye barks@");
				
				var avatar_goodbye = "@Replace with Avatar's goodbye bark@";
				var npc_goodbye = "@Replace with npc's goodbye bark@";
				
				//function that is called, do not change this:
				sayGoodbye(item, npc_goodbye, avatar_goodbye);
				break;
	
		}                               
	}
	else scheduleBarks(item);
}