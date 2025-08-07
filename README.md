Classes:



-Controller: MassmartFormController
-TODO: Connect logger to commonly used services
-TODO: Push payload to endpoint to create assessment instead of to direct incident create
	-Methods:
		-submitIncident(@RequestParam("g-recaptcha-response") String captchaResponse,
                                 @RequestParam("reporterName") String reporterName,
                                 @RequestParam("reporterEmail") String reporterEmail,
                                 Model model)
		-Call recaptchaService.verify. If error, show error on front end and log warning
		-else
			-Build json payload of default orgId for Africa
			-Add reporter name and reporter email to a payload
			-Create a header set:
				-MediaType:application/json
				-Authorization:Bearer + Hard coded token (want to use existing service if in real repo)
			-Exchange payload with UAT
				-If error, show "Failed to submit incident to OneTrust" to user on front end
				-Log error: "Failed to register incident reported by {{username}} {{user email}} {{statusCode}} {{error response}}
				-redirect user to incident submit page
				else:
					-serve thank you page
		-getIncidentForm
			-set up recaptcha
			-serve MassmartFormPOC
			
-Resources: MassmartIncident
	-I created this form backing pojo but dont reference it in the controller layer
	-Can be removed if the purely RequestParam based approach in the controller is ok with everyone
	
-Services: CaptchaService
	-TODO: Move this client secret to akeyless
	-Methods:
		-verify: sends secret and token forward to google GCP servies
		-If response is empty return false
		-If response is successful return true
		-else log warning that validation failed
		
-Resources: application.properties
	-I have a recaptcha client secret and site key
	-Templates: MassmartFormPOC is the real version of the form. Others are past iterations of attempted pulldowns which are all bad
	-Templates: Thank you page
		-TODO: Add button to return to incident submit
		
-TODO: write testing automation
